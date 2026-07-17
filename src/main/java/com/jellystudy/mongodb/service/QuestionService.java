package com.jellystudy.mongodb.service;

import com.jellystudy.mongodb.domain.CommentTargetType;
import com.jellystudy.mongodb.domain.KnowledgePointDocument;
import com.jellystudy.mongodb.domain.QuestionDocument;
import com.jellystudy.mongodb.domain.QuestionStatus;
import com.jellystudy.mongodb.dto.CreateAnswerRequest;
import com.jellystudy.mongodb.dto.CreateCommentRequest;
import com.jellystudy.mongodb.dto.CreateQuestionRequest;
import com.jellystudy.mongodb.dto.HotAnswerResponse;
import com.jellystudy.mongodb.dto.QuestionCountResponse;
import com.jellystudy.mongodb.dto.SupportRequest;
import com.jellystudy.mongodb.dto.UpdateAnswerRequest;
import com.jellystudy.mongodb.dto.UpdateCommentRequest;
import com.jellystudy.mongodb.dto.UpdateQuestionRequest;
import com.jellystudy.mongodb.repository.KnowledgePointRepository;
import com.jellystudy.mongodb.repository.QuestionRepository;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
public class QuestionService {

    private static final String DELETED_ANSWER_PLACEHOLDER = "该回答已删除";
    private static final String DELETED_COMMENT_PLACEHOLDER = "该评论已删除";
    private static final String LOAD_TEST_TAG = "LOAD_TEST";

    private final QuestionRepository questionRepository;
    private final KnowledgePointRepository knowledgePointRepository;
    private final KnowledgePointService knowledgePointService;
    private final MongoTemplate mongoTemplate;

    public QuestionService(
            QuestionRepository questionRepository,
            KnowledgePointRepository knowledgePointRepository,
            KnowledgePointService knowledgePointService,
            MongoTemplate mongoTemplate
    ) {
        this.questionRepository = questionRepository;
        this.knowledgePointRepository = knowledgePointRepository;
        this.knowledgePointService = knowledgePointService;
        this.mongoTemplate = mongoTemplate;
    }

    public QuestionDocument create(CreateQuestionRequest request) {
        List<KnowledgePointDocument> knowledgePoints = resolveKnowledgePoints(
                request.knowledgePointIds(),
                request.knowledgePointNames(),
                true
        );
        QuestionDocument question = new QuestionDocument();
        question.setTitle(request.title());
        question.setContent(request.content());
        question.setAuthorId(request.authorId());
        question.setAuthorName(request.authorName());
        question.setCourseId(defaultText(request.courseId()));
        question.setCourseName(defaultText(request.courseName()));
        question.setTags(defaultList(request.tags()));
        question.setKnowledgePointIds(extractKnowledgePointIds(knowledgePoints));
        question.setKnowledgePoints(buildKnowledgePointRefs(knowledgePoints));
        question.setLikedUserIds(new ArrayList<>());
        question.setLikeCount(0);
        question.setAnswers(new ArrayList<>());
        question.setComments(new ArrayList<>());
        question.setStats(new QuestionDocument.QuestionStats());
        question.setStatus(QuestionStatus.OPEN);
        question.setCreatedAt(LocalDateTime.now());
        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        QuestionDocument saved = questionRepository.save(question);
        knowledgePointService.refreshQuestionCount(saved.getKnowledgePointIds());
        return saved;
    }

    public List<QuestionDocument> findAll() {
        return findAll(100);
    }

    public List<QuestionDocument> findAll(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 500));
        Query query = new Query();
        query.addCriteria(Criteria.where("status").ne(QuestionStatus.DELETED.name()));
        query.addCriteria(Criteria.where("tags").ne(LOAD_TEST_TAG));
        query.with(Sort.by(Sort.Order.desc("updatedAt")));
        query.limit(safeLimit);
        return mongoTemplate.find(query, QuestionDocument.class);
    }

    public QuestionDocument findById(String id) {
        return loadQuestion(id);
    }

    public QuestionDocument getDetail(String id) {
        return loadQuestion(id);
    }

    public QuestionDocument update(String id, UpdateQuestionRequest request) {
        QuestionDocument question = loadQuestion(id);
        assertOwner(question.getAuthorId(), request.operatorUserId(), "only the question author can update the question");
        if (question.getStatus() == QuestionStatus.DELETED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "deleted questions cannot be updated");
        }
        List<String> oldKnowledgePointIds = new ArrayList<>(safeList(question.getKnowledgePointIds()));
        List<KnowledgePointDocument> knowledgePoints = resolveKnowledgePoints(
                request.knowledgePointIds(),
                request.knowledgePointNames(),
                true
        );
        question.setTitle(request.title());
        question.setContent(request.content());
        question.setCourseId(defaultText(request.courseId()));
        question.setCourseName(defaultText(request.courseName()));
        question.setKnowledgePointIds(extractKnowledgePointIds(knowledgePoints));
        question.setKnowledgePoints(buildKnowledgePointRefs(knowledgePoints));
        question.setTags(defaultList(request.tags()));
        question.setStatus(request.status());
        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        QuestionDocument saved = questionRepository.save(question);
        knowledgePointService.refreshQuestionCount(mergeIds(oldKnowledgePointIds, saved.getKnowledgePointIds()));
        return saved;
    }

    public void delete(String id, String operatorUserId) {
        QuestionDocument question = loadQuestion(id);
        assertOwner(question.getAuthorId(), operatorUserId, "only the question author can delete the question");
        question.setStatus(QuestionStatus.DELETED);
        question.setUpdatedAt(LocalDateTime.now());
        questionRepository.save(question);
        knowledgePointService.refreshQuestionCount(question.getKnowledgePointIds());
    }

    public QuestionDocument addAnswer(String questionId, CreateAnswerRequest request) {
        QuestionDocument question = loadQuestion(questionId);
        if (question.getStatus() == QuestionStatus.DELETED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cannot answer a deleted question");
        }
        QuestionDocument.AnswerItem answer = new QuestionDocument.AnswerItem();
        String answerId = new ObjectId().toHexString();
        answer.setAnswerId(answerId);
        QuestionDocument.AnswerItem parent = null;
        if (request.parentAnswerId() != null && !request.parentAnswerId().isBlank()) {
            parent = getAnswer(question, request.parentAnswerId());
        }
        if (parent != null) {
            answer.setParentAnswerId(parent.getAnswerId());
            answer.setRootAnswerId(parent.getRootAnswerId());
            answer.setPath(parent.getPath() + "/" + answerId);
            answer.setLevel(parent.getLevel() + 1);
            answer.setReplyToAnswerId(parent.getAnswerId());
            answer.setReplyToAuthorId(parent.getAuthorId());
            answer.setReplyToAuthorName(parent.getAuthorName());
        } else {
            answer.setParentAnswerId(null);
            answer.setRootAnswerId(answerId);
            answer.setPath("/" + answerId);
            answer.setLevel(1);
            answer.setReplyToAnswerId(null);
            answer.setReplyToAuthorId(null);
            answer.setReplyToAuthorName(null);
        }
        answer.setAuthorId(request.authorId());
        answer.setAuthorName(request.authorName());
        answer.setContent(request.content());
        answer.setDeleted(false);
        answer.setLikedUserIds(new ArrayList<>());
        answer.setLikeCount(0);
        answer.setAccepted(false);
        answer.setCreatedAt(LocalDateTime.now());
        answer.setUpdatedAt(LocalDateTime.now());
        question.getAnswers().add(answer);
        question.getAnswers().sort(Comparator.comparing(QuestionDocument.AnswerItem::getPath));
        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        return questionRepository.save(question);
    }

    public QuestionDocument updateAnswer(String questionId, String answerId, UpdateAnswerRequest request) {
        QuestionDocument question = loadQuestion(questionId);
        QuestionDocument.AnswerItem answer = getAnswer(question, answerId);
        assertOwner(answer.getAuthorId(), request.operatorUserId(), "only the answer author can update the answer");
        if (Boolean.TRUE.equals(answer.getDeleted())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "deleted answers cannot be updated");
        }
        answer.setContent(request.content());
        answer.setUpdatedAt(LocalDateTime.now());
        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        return questionRepository.save(question);
    }

    public void deleteAnswer(String questionId, String answerId, String operatorUserId) {
        QuestionDocument question = loadQuestion(questionId);
        QuestionDocument.AnswerItem answer = getAnswer(question, answerId);
        assertOwner(answer.getAuthorId(), operatorUserId, "only the answer author can delete the answer");

        answer.setDeleted(true);
        answer.setContent(DELETED_ANSWER_PLACEHOLDER);
        answer.setUpdatedAt(LocalDateTime.now());

        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        questionRepository.save(question);
    }

    public QuestionDocument addComment(String questionId, CreateCommentRequest request) {
        QuestionDocument question = loadQuestion(questionId);
        if (question.getStatus() == QuestionStatus.DELETED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cannot comment on a deleted question");
        }
        validateCommentTarget(question, request.targetType(), request.targetId());

        QuestionDocument.CommentItem parent = null;
        if (request.parentCommentId() != null && !request.parentCommentId().isBlank()) {
            parent = getComment(question, request.parentCommentId());
        }

        QuestionDocument.CommentItem comment = new QuestionDocument.CommentItem();
        String commentId = new ObjectId().toHexString();
        comment.setCommentId(commentId);
        if (parent != null) {
            comment.setTargetType(parent.getTargetType());
            comment.setTargetId(parent.getTargetId());
            comment.setParentCommentId(parent.getCommentId());
            comment.setRootCommentId(parent.getRootCommentId());
            comment.setPath(parent.getPath() + "/" + commentId);
            comment.setLevel(parent.getLevel() + 1);
        } else {
            comment.setTargetType(request.targetType());
            comment.setTargetId(request.targetId());
            comment.setParentCommentId(null);
            comment.setRootCommentId(commentId);
            comment.setPath("/" + commentId);
            comment.setLevel(1);
        }
        comment.setAuthorId(request.authorId());
        comment.setAuthorName(request.authorName());
        comment.setContent(request.content());
        comment.setDeleted(false);
        comment.setLikedUserIds(new ArrayList<>());
        comment.setLikeCount(0);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUpdatedAt(LocalDateTime.now());
        question.getComments().add(comment);
        question.getComments().sort(Comparator.comparing(QuestionDocument.CommentItem::getPath));
        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        return questionRepository.save(question);
    }

    public QuestionDocument updateComment(String questionId, String commentId, UpdateCommentRequest request) {
        QuestionDocument question = loadQuestion(questionId);
        QuestionDocument.CommentItem comment = getComment(question, commentId);
        assertOwner(comment.getAuthorId(), request.operatorUserId(), "only the comment author can update the comment");
        if (Boolean.TRUE.equals(comment.getDeleted())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "deleted comments cannot be updated");
        }
        comment.setContent(request.content());
        comment.setUpdatedAt(LocalDateTime.now());
        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        return questionRepository.save(question);
    }

    public void deleteComment(String questionId, String commentId, String operatorUserId) {
        QuestionDocument question = loadQuestion(questionId);
        QuestionDocument.CommentItem comment = getComment(question, commentId);
        assertOwner(comment.getAuthorId(), operatorUserId, "only the comment author can delete the comment");

        comment.setDeleted(true);
        comment.setContent(DELETED_COMMENT_PLACEHOLDER);
        comment.setUpdatedAt(LocalDateTime.now());

        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        questionRepository.save(question);
    }

    public QuestionDocument support(String questionId, SupportRequest request) {
        QuestionDocument question = loadQuestion(questionId);
        switch (request.targetType()) {
            case QUESTION -> incrementQuestionLike(question, request.userId());
            case ANSWER -> {
                QuestionDocument.AnswerItem answer = getAnswer(question, request.targetId());
                if (Boolean.TRUE.equals(answer.getDeleted())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cannot support a deleted answer");
                }
                incrementAnswerLike(answer, request.userId());
            }
            case COMMENT -> {
                QuestionDocument.CommentItem comment = getComment(question, request.targetId());
                if (Boolean.TRUE.equals(comment.getDeleted())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cannot support a deleted comment");
                }
                incrementCommentLike(comment, request.userId());
            }
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "unsupported support target");
        }
        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        return questionRepository.save(question);
    }

    public QuestionDocument cancelSupport(String questionId, SupportRequest request) {
        QuestionDocument question = loadQuestion(questionId);
        switch (request.targetType()) {
            case QUESTION -> decrementQuestionLike(question);
            case ANSWER -> {
                QuestionDocument.AnswerItem answer = getAnswer(question, request.targetId());
                decrementAnswerLike(answer);
            }
            case COMMENT -> {
                QuestionDocument.CommentItem comment = getComment(question, request.targetId());
                decrementCommentLike(comment);
            }
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "unsupported support target");
        }
        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        return questionRepository.save(question);
    }

    public QuestionCountResponse countQuestions() {
        long totalNonDeleted = questionRepository.countByStatusNot(QuestionStatus.DELETED);
        long loadTestNonDeleted = mongoTemplate.getCollection("questions")
                .countDocuments(Filters.and(
                        Filters.eq("tags", LOAD_TEST_TAG),
                        Filters.ne("status", QuestionStatus.DELETED.name())
                ));
        return new QuestionCountResponse(Math.max(0, totalNonDeleted - loadTestNonDeleted));
    }

    public QuestionDocument findHottestQuestion() {
        Query query = new Query();
        query.addCriteria(Criteria.where("status").is(QuestionStatus.OPEN.name()));
        query.addCriteria(Criteria.where("tags").ne(LOAD_TEST_TAG));
        query.with(Sort.by(Sort.Order.desc("stats.hotScore"), Sort.Order.desc("updatedAt")));
        query.limit(1);
        QuestionDocument hottest = mongoTemplate.findOne(query, QuestionDocument.class);
        if (hottest == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "no hot question found");
        }
        return hottest;
    }

    public List<HotAnswerResponse> findHighSupportAnswers(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        MongoCollection<org.bson.Document> collection = mongoTemplate.getCollection("questions");
        List<org.bson.Document> pipeline = List.of(
                new org.bson.Document("$match", new org.bson.Document("status", new org.bson.Document("$nin", List.of("ARCHIVED", "DELETED")))
                        .append("tags", new org.bson.Document("$ne", LOAD_TEST_TAG))),
                new org.bson.Document("$unwind", "$answers"),
                new org.bson.Document("$match", new org.bson.Document("answers.deleted", new org.bson.Document("$ne", true))),
                new org.bson.Document("$sort", new org.bson.Document("answers.likeCount", -1).append("answers.createdAt", -1)),
                new org.bson.Document("$limit", safeLimit),
                new org.bson.Document("$project", new org.bson.Document("questionId", "$_id")
                        .append("questionTitle", "$title")
                        .append("answerId", "$answers.answerId")
                        .append("answerAuthorId", "$answers.authorId")
                        .append("answerAuthorName", "$answers.authorName")
                        .append("content", "$answers.content")
                        .append("likeCount", "$answers.likeCount")
                        .append("createdAt", "$answers.createdAt"))
        );

        return collection.aggregate(pipeline)
                .allowDiskUse(true)
                .into(new ArrayList<>())
                .stream()
                .map(document -> new HotAnswerResponse(
                        valueAsString(document.get("questionId")),
                        document.getString("questionTitle"),
                        document.getString("answerId"),
                        document.getString("answerAuthorId"),
                        document.getString("answerAuthorName"),
                        document.getString("content"),
                        document.getInteger("likeCount", 0),
                        toLocalDateTime(document.get("createdAt"))
                ))
                .toList();
    }

    public List<QuestionDocument> findRecommendations() {
        Query query = new Query();
        query.addCriteria(Criteria.where("status").is(QuestionStatus.OPEN.name()));
        query.addCriteria(Criteria.where("tags").ne(LOAD_TEST_TAG));
        query.with(Sort.by(Sort.Order.desc("stats.recommendationScore"), Sort.Order.desc("updatedAt")));
        query.limit(10);
        return mongoTemplate.find(query, QuestionDocument.class);
    }

    public List<QuestionDocument> findByKnowledgePoint(String knowledgePointId) {
        if (!knowledgePointRepository.existsById(knowledgePointId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "knowledge point not found");
        }
        Query query = new Query();
        query.addCriteria(Criteria.where("status").is(QuestionStatus.OPEN.name()));
        query.addCriteria(Criteria.where("tags").ne(LOAD_TEST_TAG));
        query.addCriteria(Criteria.where("knowledgePointIds").is(knowledgePointId));
        query.with(Sort.by(Sort.Order.desc("stats.hotScore"), Sort.Order.desc("updatedAt")));
        query.limit(200);
        return mongoTemplate.find(query, QuestionDocument.class);
    }

    public List<QuestionDocument> findByKnowledgePointKeyword(String keyword) {
        List<String> knowledgePointIds = knowledgePointService.findByKeyword(keyword).stream()
                .map(KnowledgePointDocument::getId)
                .toList();
        if (knowledgePointIds.isEmpty()) {
            return List.of();
        }
        Query query = new Query();
        query.addCriteria(Criteria.where("status").is(QuestionStatus.OPEN.name()));
        query.addCriteria(Criteria.where("tags").ne(LOAD_TEST_TAG));
        query.addCriteria(Criteria.where("knowledgePointIds").in(knowledgePointIds));
        query.with(Sort.by(Sort.Order.desc("stats.hotScore"), Sort.Order.desc("updatedAt")));
        query.limit(200);
        return mongoTemplate.find(query, QuestionDocument.class);
    }

    private QuestionDocument loadQuestion(String id) {
        QuestionDocument question = questionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "question not found"));
        if (safeList(question.getTags()).contains(LOAD_TEST_TAG)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "question not found");
        }
        return question;
    }

    private List<KnowledgePointDocument> resolveKnowledgePoints(
            List<String> knowledgePointIds,
            List<String> knowledgePointNames,
            boolean required
    ) {
        Map<String, KnowledgePointDocument> resolved = new LinkedHashMap<>();

        for (String knowledgePointId : normalizeTokens(knowledgePointIds)) {
            KnowledgePointDocument knowledgePoint = knowledgePointRepository.findById(knowledgePointId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "knowledge point not found: " + knowledgePointId
                    ));
            resolved.putIfAbsent(knowledgePoint.getId(), knowledgePoint);
        }

        for (String knowledgePointName : normalizeTokens(knowledgePointNames)) {
            KnowledgePointDocument knowledgePoint = knowledgePointRepository.findFirstByNameIgnoreCase(knowledgePointName)
                    .orElseGet(() -> createAutoKnowledgePoint(knowledgePointName));
            resolved.putIfAbsent(knowledgePoint.getId(), knowledgePoint);
        }

        if (required && resolved.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "at least one knowledge point is required");
        }

        return new ArrayList<>(resolved.values());
    }

    private KnowledgePointDocument createAutoKnowledgePoint(String knowledgePointName) {
        KnowledgePointDocument knowledgePoint = new KnowledgePointDocument();
        knowledgePoint.setCode("AUTO-" + new ObjectId().toHexString());
        knowledgePoint.setName(knowledgePointName);
        knowledgePoint.setCourseId("");
        knowledgePoint.setCourseName("自定义知识点");
        knowledgePoint.setDescription("前端提问时自动添加的知识点");
        knowledgePoint.setDifficulty(1);
        knowledgePoint.setPrerequisiteIds(new ArrayList<>());
        knowledgePoint.setQuestionCount(0);
        knowledgePoint.setCreatedAt(LocalDateTime.now());
        knowledgePoint.setUpdatedAt(LocalDateTime.now());
        return knowledgePointRepository.save(knowledgePoint);
    }

    private List<String> normalizeTokens(List<String> values) {
        if (values == null || values.isEmpty()) {
            return List.of();
        }

        return values.stream()
                .filter(Objects::nonNull)
                .flatMap(value -> List.of(value.split("[,，;；、\\n\\r]+")).stream())
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .distinct()
                .toList();
    }

    private List<String> extractKnowledgePointIds(List<KnowledgePointDocument> knowledgePoints) {
        return knowledgePoints.stream().map(KnowledgePointDocument::getId).toList();
    }

    private List<QuestionDocument.KnowledgePointRef> buildKnowledgePointRefs(List<KnowledgePointDocument> knowledgePoints) {
        return knowledgePoints.stream().map(item -> {
            QuestionDocument.KnowledgePointRef ref = new QuestionDocument.KnowledgePointRef();
            ref.setKnowledgePointId(item.getId());
            ref.setKnowledgePointName(item.getName());
            return ref;
        }).toList();
    }

    private QuestionDocument.AnswerItem getAnswer(QuestionDocument question, String answerId) {
        return question.getAnswers().stream()
                .filter(item -> Objects.equals(item.getAnswerId(), answerId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "answer not found"));
    }

    private QuestionDocument.CommentItem getComment(QuestionDocument question, String commentId) {
        return question.getComments().stream()
                .filter(item -> Objects.equals(item.getCommentId(), commentId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "comment not found"));
    }

    private void validateCommentTarget(QuestionDocument question, CommentTargetType targetType, String targetId) {
        if (targetType == CommentTargetType.QUESTION && !Objects.equals(question.getId(), targetId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "question comment targetId must match the question id");
        }
        if (targetType == CommentTargetType.ANSWER) {
            QuestionDocument.AnswerItem answer = getAnswer(question, targetId);
            if (Boolean.TRUE.equals(answer.getDeleted())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cannot comment on a deleted answer");
            }
        }
    }

    private void incrementQuestionLike(QuestionDocument question, String userId) {
        if (question.getLikedUserIds() == null) {
            question.setLikedUserIds(new ArrayList<>());
        }
        question.getLikedUserIds().add(userId);
        question.setLikeCount(safeCount(question.getLikeCount()) + 1);
    }

    private void incrementAnswerLike(QuestionDocument.AnswerItem answer, String userId) {
        if (answer.getLikedUserIds() == null) {
            answer.setLikedUserIds(new ArrayList<>());
        }
        answer.getLikedUserIds().add(userId);
        answer.setLikeCount(safeCount(answer.getLikeCount()) + 1);
    }

    private void incrementCommentLike(QuestionDocument.CommentItem comment, String userId) {
        if (comment.getLikedUserIds() == null) {
            comment.setLikedUserIds(new ArrayList<>());
        }
        comment.getLikedUserIds().add(userId);
        comment.setLikeCount(safeCount(comment.getLikeCount()) + 1);
    }

    private void decrementQuestionLike(QuestionDocument question) {
        question.setLikeCount(Math.max(0, safeCount(question.getLikeCount()) - 1));
    }

    private void decrementAnswerLike(QuestionDocument.AnswerItem answer) {
        answer.setLikeCount(Math.max(0, safeCount(answer.getLikeCount()) - 1));
    }

    private void decrementCommentLike(QuestionDocument.CommentItem comment) {
        comment.setLikeCount(Math.max(0, safeCount(comment.getLikeCount()) - 1));
    }

    private int safeCount(Integer value) {
        return value == null ? 0 : value;
    }

    private String valueAsString(Object value) {
        return value == null ? null : value.toString();
    }

    private LocalDateTime toLocalDateTime(Object value) {
        if (value instanceof LocalDateTime localDateTime) {
            return localDateTime;
        }
        if (value instanceof Date date) {
            return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        }
        return null;
    }

    private void assertOwner(String ownerUserId, String operatorUserId, String message) {
        if (!Objects.equals(ownerUserId, operatorUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, message);
        }
    }

    private List<String> defaultList(List<String> values) {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }

    private String defaultText(String value) {
        return value == null ? "" : value;
    }

    private List<String> safeList(List<String> values) {
        return values == null ? List.of() : values;
    }

    private List<String> mergeIds(List<String> first, List<String> second) {
        Set<String> merged = new LinkedHashSet<>();
        merged.addAll(safeList(first));
        merged.addAll(safeList(second));
        return new ArrayList<>(merged);
    }

    private void recalculateStats(QuestionDocument question) {
        question.setLikeCount(safeCount(question.getLikeCount()));
        int answerLikeCount = 0;
        int visibleAnswerCount = 0;
        int rootAnswerCount = 0;
        int answerReplyCount = 0;
        for (QuestionDocument.AnswerItem answer : question.getAnswers()) {
            answer.setLikeCount(safeCount(answer.getLikeCount()));
            if (!Boolean.TRUE.equals(answer.getDeleted())) {
                answerLikeCount += answer.getLikeCount();
                visibleAnswerCount++;
                if (answer.getLevel() != null && answer.getLevel() > 1) {
                    answerReplyCount++;
                } else {
                    rootAnswerCount++;
                }
            }
        }

        int commentLikeCount = 0;
        int visibleCommentCount = 0;
        for (QuestionDocument.CommentItem comment : question.getComments()) {
            comment.setLikeCount(safeCount(comment.getLikeCount()));
            if (!Boolean.TRUE.equals(comment.getDeleted())) {
                commentLikeCount += comment.getLikeCount();
                visibleCommentCount++;
            }
        }

        QuestionDocument.QuestionStats stats = question.getStats() == null
                ? new QuestionDocument.QuestionStats()
                : question.getStats();
        stats.setRootAnswerCount(rootAnswerCount);
        stats.setAnswerCount(visibleAnswerCount);
        stats.setAnswerReplyCount(answerReplyCount);
        stats.setCommentCount(visibleCommentCount);
        stats.setTotalSupportCount(question.getLikeCount() + answerLikeCount + commentLikeCount);
        int hotScore = question.getLikeCount() * 3
                + stats.getRootAnswerCount() * 5
                + stats.getAnswerReplyCount() * 3
                + answerLikeCount * 2
                + commentLikeCount
                + visibleCommentCount;
        stats.setHotScore(hotScore);
        stats.setRecommendationScore(hotScore + safeList(question.getKnowledgePointIds()).size() * 2 + safeList(question.getTags()).size());
        question.setStats(stats);
    }
}
