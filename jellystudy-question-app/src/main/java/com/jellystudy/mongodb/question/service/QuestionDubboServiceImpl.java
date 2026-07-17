package com.jellystudy.mongodb.question.service;

import com.jellystudy.mongodb.api.EvaluationDubboService;
import com.jellystudy.mongodb.api.KnowledgePointDubboService;
import com.jellystudy.mongodb.api.QuestionDubboService;
import com.jellystudy.mongodb.domain.CommentTargetType;
import com.jellystudy.mongodb.domain.KnowledgePointDocument;
import com.jellystudy.mongodb.domain.QuestionDocument;
import com.jellystudy.mongodb.domain.QuestionStatus;
import com.jellystudy.mongodb.dto.CreateAnswerRequest;
import com.jellystudy.mongodb.dto.CreateCommentRequest;
import com.jellystudy.mongodb.dto.CreateQuestionRequest;
import com.jellystudy.mongodb.dto.HotAnswerResponse;
import com.jellystudy.mongodb.dto.QuestionLeaderboardItem;
import com.jellystudy.mongodb.dto.QuestionCountResponse;
import com.jellystudy.mongodb.dto.QuestionViewHistoryItem;
import com.jellystudy.mongodb.dto.SupportRequest;
import com.jellystudy.mongodb.dto.UpdateAnswerRequest;
import com.jellystudy.mongodb.dto.UpdateCommentRequest;
import com.jellystudy.mongodb.dto.UpdateQuestionRequest;
import com.jellystudy.mongodb.exception.JellyStudyException;
import com.jellystudy.mongodb.question.repository.QuestionRepository;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.annotation.DubboService;
import org.apache.dubbo.rpc.RpcException;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@DubboService
@Service
public class QuestionDubboServiceImpl implements QuestionDubboService {

    private static final Logger log = LoggerFactory.getLogger(QuestionDubboServiceImpl.class);
    private static final String DELETED_ANSWER_PLACEHOLDER = "[deleted answer]";
    private static final String DELETED_COMMENT_PLACEHOLDER = "[deleted comment]";
    private static final String LOAD_TEST_TAG = "LOAD_TEST";

    private final QuestionRepository questionRepository;
    private final MongoTemplate mongoTemplate;
    private final QuestionRedisService questionRedisService;
    private final GrowthEventPublisher growthEventPublisher;

    @DubboReference(check = false, timeout = 15000, retries = 0)
    private KnowledgePointDubboService knowledgePointDubboService;

    @DubboReference(check = false, timeout = 15000, retries = 0)
    private EvaluationDubboService evaluationDubboService;

    public QuestionDubboServiceImpl(
            QuestionRepository questionRepository,
            MongoTemplate mongoTemplate,
            QuestionRedisService questionRedisService,
            GrowthEventPublisher growthEventPublisher
    ) {
        this.questionRepository = questionRepository;
        this.mongoTemplate = mongoTemplate;
        this.questionRedisService = questionRedisService;
        this.growthEventPublisher = growthEventPublisher;
    }

    @Override
    public QuestionDocument create(CreateQuestionRequest request) {
        List<KnowledgePointDocument> knowledgePoints = knowledgePointDubboService.resolveKnowledgePoints(
                request.getKnowledgePointIds(),
                request.getKnowledgePointNames(),
                true
        );
        QuestionDocument question = new QuestionDocument();
        question.setTitle(request.getTitle());
        question.setContent(request.getContent());
        question.setAuthorId(request.getAuthorId());
        question.setAuthorName(request.getAuthorName());
        question.setCourseId(defaultText(request.getCourseId()));
        question.setCourseName(defaultText(request.getCourseName()));
        question.setTags(defaultList(request.getTags()));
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
        questionRedisService.cacheQuestion(saved);
        knowledgePointDubboService.refreshQuestionCount(saved.getKnowledgePointIds());
        growthEventPublisher.publishQuestionCreated(saved.getId(), saved.getAuthorId(), saved.getAuthorName());
        return evaluateQuestionSafely(saved);
    }

    @Override
    public List<QuestionDocument> findAll(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 500));
        Query query = new Query();
        query.addCriteria(Criteria.where("status").ne(QuestionStatus.DELETED.name()));
        query.addCriteria(Criteria.where("tags").ne(LOAD_TEST_TAG));
        query.with(Sort.by(Sort.Order.desc("updatedAt")));
        query.limit(safeLimit);
        return mongoTemplate.find(query, QuestionDocument.class);
    }

    @Override
    public QuestionDocument findById(String id) {
        return loadQuestion(id);
    }

    @Override
    public QuestionDocument getDetail(String id, String viewerUserId) {
        QuestionDocument question = questionRedisService.getCachedQuestion(id)
                .filter(item -> item.getStatus() != QuestionStatus.DELETED && !safeList(item.getTags()).contains(LOAD_TEST_TAG))
                .orElseGet(() -> {
                    QuestionDocument loaded = loadQuestion(id);
                    questionRedisService.cacheQuestion(loaded);
                    return loaded;
                });
        questionRedisService.recordQuestionView(question.getId(), viewerUserId);
        return question;
    }

    @Override
    public QuestionDocument update(String id, UpdateQuestionRequest request) {
        QuestionDocument question = loadQuestion(id);
        assertOwner(question.getAuthorId(), request.operatorUserId(), "only the question author can update the question");
        if (question.getStatus() == QuestionStatus.DELETED) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "deleted questions cannot be updated");
        }

        List<String> oldKnowledgePointIds = new ArrayList<>(safeList(question.getKnowledgePointIds()));
        List<KnowledgePointDocument> knowledgePoints = knowledgePointDubboService.resolveKnowledgePoints(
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
        questionRedisService.cacheQuestion(saved);
        knowledgePointDubboService.refreshQuestionCount(mergeIds(oldKnowledgePointIds, saved.getKnowledgePointIds()));
        return saved;
    }

    @Override
    public void delete(String id, String operatorUserId) {
        QuestionDocument question = loadQuestion(id);
        assertOwner(question.getAuthorId(), operatorUserId, "only the question author can delete the question");
        question.setStatus(QuestionStatus.DELETED);
        question.setUpdatedAt(LocalDateTime.now());
        questionRepository.save(question);
        questionRedisService.removeQuestionFromRedis(question.getId());
        knowledgePointDubboService.refreshQuestionCount(question.getKnowledgePointIds());
    }

    @Override
    public QuestionDocument addAnswer(String questionId, CreateAnswerRequest request) {
        QuestionDocument question = loadQuestion(questionId);
        if (question.getStatus() == QuestionStatus.DELETED) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "cannot answer a deleted question");
        }
        QuestionDocument.AnswerItem answer = new QuestionDocument.AnswerItem();
        String answerId = new ObjectId().toHexString();
        answer.setAnswerId(answerId);
        QuestionDocument.AnswerItem parent = null;
        if (request.getParentAnswerId() != null && !request.getParentAnswerId().isBlank()) {
            parent = getAnswer(question, request.getParentAnswerId());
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
        answer.setAuthorId(request.getAuthorId());
        answer.setAuthorName(request.getAuthorName());
        answer.setContent(request.getContent());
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
        QuestionDocument saved = questionRepository.save(question);
        questionRedisService.incrementPopularScore(questionId, QuestionRedisService.ANSWER_CREATED_WEIGHT);
        questionRedisService.cacheQuestion(saved);
        growthEventPublisher.publishAnswerCreated(saved.getId(), answerId, answer.getAuthorId(), answer.getAuthorName());
        return evaluateAnswerSafely(saved, answerId);
    }

    @Override
    public QuestionDocument updateAnswer(String questionId, String answerId, UpdateAnswerRequest request) {
        QuestionDocument question = loadQuestion(questionId);
        QuestionDocument.AnswerItem answer = getAnswer(question, answerId);
        assertOwner(answer.getAuthorId(), request.operatorUserId(), "only the answer author can update the answer");
        if (Boolean.TRUE.equals(answer.getDeleted())) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "deleted answers cannot be updated");
        }
        answer.setContent(request.content());
        answer.setUpdatedAt(LocalDateTime.now());
        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        QuestionDocument saved = questionRepository.save(question);
        questionRedisService.cacheQuestion(saved);
        return saved;
    }

    @Override
    public void deleteAnswer(String questionId, String answerId, String operatorUserId) {
        QuestionDocument question = loadQuestion(questionId);
        QuestionDocument.AnswerItem answer = getAnswer(question, answerId);
        assertOwner(answer.getAuthorId(), operatorUserId, "only the answer author can delete the answer");

        answer.setDeleted(true);
        answer.setContent(DELETED_ANSWER_PLACEHOLDER);
        answer.setUpdatedAt(LocalDateTime.now());

        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        QuestionDocument saved = questionRepository.save(question);
        questionRedisService.cacheQuestion(saved);
    }

    @Override
    public QuestionDocument addComment(String questionId, CreateCommentRequest request) {
        QuestionDocument question = loadQuestion(questionId);
        if (question.getStatus() == QuestionStatus.DELETED) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "cannot comment on a deleted question");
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
        QuestionDocument saved = questionRepository.save(question);
        questionRedisService.incrementPopularScore(questionId, QuestionRedisService.COMMENT_CREATED_WEIGHT);
        questionRedisService.cacheQuestion(saved);
        growthEventPublisher.publishCommentCreated(saved.getId(), commentId, comment.getAuthorId(), comment.getAuthorName());
        return saved;
    }

    @Override
    public QuestionDocument updateComment(String questionId, String commentId, UpdateCommentRequest request) {
        QuestionDocument question = loadQuestion(questionId);
        QuestionDocument.CommentItem comment = getComment(question, commentId);
        assertOwner(comment.getAuthorId(), request.operatorUserId(), "only the comment author can update the comment");
        if (Boolean.TRUE.equals(comment.getDeleted())) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "deleted comments cannot be updated");
        }
        comment.setContent(request.content());
        comment.setUpdatedAt(LocalDateTime.now());
        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        QuestionDocument saved = questionRepository.save(question);
        questionRedisService.cacheQuestion(saved);
        return saved;
    }

    @Override
    public void deleteComment(String questionId, String commentId, String operatorUserId) {
        QuestionDocument question = loadQuestion(questionId);
        QuestionDocument.CommentItem comment = getComment(question, commentId);
        assertOwner(comment.getAuthorId(), operatorUserId, "only the comment author can delete the comment");

        comment.setDeleted(true);
        comment.setContent(DELETED_COMMENT_PLACEHOLDER);
        comment.setUpdatedAt(LocalDateTime.now());

        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        QuestionDocument saved = questionRepository.save(question);
        questionRedisService.cacheQuestion(saved);
    }

    @Override
    public QuestionDocument support(String questionId, SupportRequest request) {
        QuestionDocument question = loadQuestion(questionId);
        double popularityDelta;
        switch (request.targetType()) {
            case QUESTION -> {
                incrementQuestionLike(question, request.userId());
                popularityDelta = QuestionRedisService.QUESTION_SUPPORT_WEIGHT;
            }
            case ANSWER -> {
                QuestionDocument.AnswerItem answer = getAnswer(question, request.targetId());
                if (Boolean.TRUE.equals(answer.getDeleted())) {
                    throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "cannot support a deleted answer");
                }
                incrementAnswerLike(answer, request.userId());
                popularityDelta = QuestionRedisService.ANSWER_SUPPORT_WEIGHT;
                growthEventPublisher.publishAnswerLiked(question.getId(), answer.getAnswerId(), answer.getAuthorId(), request.userId(), request.userId());
            }
            case COMMENT -> {
                QuestionDocument.CommentItem comment = getComment(question, request.targetId());
                if (Boolean.TRUE.equals(comment.getDeleted())) {
                    throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "cannot support a deleted comment");
                }
                incrementCommentLike(comment, request.userId());
                popularityDelta = QuestionRedisService.COMMENT_SUPPORT_WEIGHT;
            }
            default -> throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "unsupported support target");
        }
        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        QuestionDocument saved = questionRepository.save(question);
        questionRedisService.incrementPopularScore(questionId, popularityDelta);
        questionRedisService.cacheQuestion(saved);
        return saved;
    }

    @Override
    public QuestionDocument cancelSupport(String questionId, SupportRequest request) {
        QuestionDocument question = loadQuestion(questionId);
        double popularityDelta;
        switch (request.targetType()) {
            case QUESTION -> {
                decrementQuestionLike(question, request.userId());
                popularityDelta = -QuestionRedisService.QUESTION_SUPPORT_WEIGHT;
            }
            case ANSWER -> {
                decrementAnswerLike(getAnswer(question, request.targetId()), request.userId());
                popularityDelta = -QuestionRedisService.ANSWER_SUPPORT_WEIGHT;
            }
            case COMMENT -> {
                decrementCommentLike(getComment(question, request.targetId()), request.userId());
                popularityDelta = -QuestionRedisService.COMMENT_SUPPORT_WEIGHT;
            }
            default -> throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "unsupported support target");
        }
        question.setUpdatedAt(LocalDateTime.now());
        recalculateStats(question);
        QuestionDocument saved = questionRepository.save(question);
        questionRedisService.incrementPopularScore(questionId, popularityDelta);
        questionRedisService.cacheQuestion(saved);
        return saved;
    }

    @Override
    public QuestionCountResponse countQuestions() {
        long totalNonDeleted = questionRepository.countByStatusNot(QuestionStatus.DELETED);
        long loadTestNonDeleted = mongoTemplate.getCollection("questions")
                .countDocuments(Filters.and(
                        Filters.eq("tags", LOAD_TEST_TAG),
                        Filters.ne("status", QuestionStatus.DELETED.name())
                ));
        return new QuestionCountResponse(Math.max(0, totalNonDeleted - loadTestNonDeleted));
    }

    @Override
    public QuestionDocument findHottestQuestion() {
        List<QuestionLeaderboardItem> popularQuestions = findPopularQuestions(1);
        if (!popularQuestions.isEmpty() && popularQuestions.getFirst().getQuestion() != null) {
            return popularQuestions.getFirst().getQuestion();
        }
        Query query = new Query();
        query.addCriteria(Criteria.where("status").is(QuestionStatus.OPEN.name()));
        query.addCriteria(Criteria.where("tags").ne(LOAD_TEST_TAG));
        query.with(Sort.by(Sort.Order.desc("stats.hotScore"), Sort.Order.desc("updatedAt")));
        query.limit(1);
        QuestionDocument hottest = mongoTemplate.findOne(query, QuestionDocument.class);
        if (hottest == null) {
            throw new JellyStudyException(HttpStatus.NOT_FOUND.value(), "no hot question found");
        }
        return hottest;
    }

    @Override
    public List<QuestionLeaderboardItem> findPopularQuestions(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        List<QuestionRedisService.RedisQuestionScore> scores = questionRedisService.getPopularQuestions(safeLimit);
        if (scores.isEmpty()) {
            return findPopularQuestionsFromMongo(safeLimit);
        }
        Map<String, QuestionDocument> questionById = loadQuestionMap(scores.stream()
                .map(QuestionRedisService.RedisQuestionScore::questionId)
                .toList());

        List<QuestionLeaderboardItem> result = new ArrayList<>();
        int rank = 1;
        for (QuestionRedisService.RedisQuestionScore score : scores) {
            QuestionDocument question = questionById.get(score.questionId());
            if (question == null || question.getStatus() != QuestionStatus.OPEN) {
                continue;
            }
            result.add(new QuestionLeaderboardItem(rank++, score.score(), score.lastActivityAt(), question));
        }
        return result;
    }

    @Override
    public List<QuestionDocument> findMostViewedQuestions(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        List<String> questionIds = questionRedisService.getMostViewedQuestionIds(safeLimit);
        if (questionIds.isEmpty()) {
            return findAll(safeLimit);
        }
        Map<String, QuestionDocument> questionById = loadQuestionMap(questionIds);
        List<QuestionDocument> result = new ArrayList<>();
        for (String questionId : questionIds) {
            QuestionDocument question = questionById.get(questionId);
            if (question != null && question.getStatus() == QuestionStatus.OPEN) {
                result.add(question);
            }
        }
        return result;
    }

    @Override
    public List<QuestionViewHistoryItem> findRecentViewHistory(String viewerUserId, int limit) {
        if (viewerUserId == null || viewerUserId.isBlank()) {
            return List.of();
        }
        List<QuestionRedisService.RedisQuestionHistory> historyItems = questionRedisService.getRecentViewHistory(viewerUserId, limit);
        if (historyItems.isEmpty()) {
            return List.of();
        }
        Map<String, QuestionDocument> questionById = loadQuestionMap(historyItems.stream()
                .map(QuestionRedisService.RedisQuestionHistory::questionId)
                .toList());
        List<QuestionViewHistoryItem> result = new ArrayList<>();
        for (QuestionRedisService.RedisQuestionHistory item : historyItems) {
            QuestionDocument question = questionById.get(item.questionId());
            if (question == null || question.getStatus() == QuestionStatus.DELETED) {
                continue;
            }
            result.add(new QuestionViewHistoryItem(viewerUserId, item.viewedAt(), question));
        }
        return result;
    }

    @Override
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

    @Override
    public List<QuestionDocument> findRecommendations() {
        Query query = new Query();
        query.addCriteria(Criteria.where("status").is(QuestionStatus.OPEN.name()));
        query.addCriteria(Criteria.where("tags").ne(LOAD_TEST_TAG));
        query.with(Sort.by(Sort.Order.desc("stats.recommendationScore"), Sort.Order.desc("updatedAt")));
        query.limit(10);
        return mongoTemplate.find(query, QuestionDocument.class);
    }

    @Override
    public List<QuestionDocument> findByKnowledgePoint(String knowledgePointId) {
        knowledgePointDubboService.findById(knowledgePointId);
        Query query = new Query();
        query.addCriteria(Criteria.where("status").is(QuestionStatus.OPEN.name()));
        query.addCriteria(Criteria.where("tags").ne(LOAD_TEST_TAG));
        query.addCriteria(Criteria.where("knowledgePointIds").is(knowledgePointId));
        query.with(Sort.by(Sort.Order.desc("stats.hotScore"), Sort.Order.desc("updatedAt")));
        query.limit(200);
        return mongoTemplate.find(query, QuestionDocument.class);
    }

    @Override
    public List<QuestionDocument> findByKnowledgePointKeyword(String keyword) {
        List<String> knowledgePointIds = knowledgePointDubboService.findByKeyword(keyword).stream()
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

    @Override
    public long countActiveQuestionsByKnowledgePoint(String knowledgePointId) {
        if (knowledgePointId == null || knowledgePointId.isBlank()) {
            return 0L;
        }
        return questionRepository.countByKnowledgePointIdsContainingAndStatusNot(knowledgePointId, QuestionStatus.DELETED);
    }

    private QuestionDocument loadQuestion(String id) {
        QuestionDocument question = questionRepository.findById(id)
                .orElseThrow(() -> new JellyStudyException(HttpStatus.NOT_FOUND.value(), "question not found"));
        if (safeList(question.getTags()).contains(LOAD_TEST_TAG)) {
            throw new JellyStudyException(HttpStatus.NOT_FOUND.value(), "question not found");
        }
        return question;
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
                .orElseThrow(() -> new JellyStudyException(HttpStatus.NOT_FOUND.value(), "answer not found"));
    }

    private QuestionDocument.CommentItem getComment(QuestionDocument question, String commentId) {
        return question.getComments().stream()
                .filter(item -> Objects.equals(item.getCommentId(), commentId))
                .findFirst()
                .orElseThrow(() -> new JellyStudyException(HttpStatus.NOT_FOUND.value(), "comment not found"));
    }

    private void validateCommentTarget(QuestionDocument question, CommentTargetType targetType, String targetId) {
        if (targetType == CommentTargetType.QUESTION && !Objects.equals(question.getId(), targetId)) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "question comment targetId must match the question id");
        }
        if (targetType == CommentTargetType.ANSWER) {
            QuestionDocument.AnswerItem answer = getAnswer(question, targetId);
            if (Boolean.TRUE.equals(answer.getDeleted())) {
                throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "cannot comment on a deleted answer");
            }
        }
    }

    private void incrementQuestionLike(QuestionDocument question, String userId) {
        if (question.getLikedUserIds() == null) {
            question.setLikedUserIds(new ArrayList<>());
        }
        if (question.getLikedUserIds().contains(userId)) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "user already supported this question");
        }
        question.getLikedUserIds().add(userId);
        question.setLikeCount(safeCount(question.getLikeCount()) + 1);
    }

    private void incrementAnswerLike(QuestionDocument.AnswerItem answer, String userId) {
        if (answer.getLikedUserIds() == null) {
            answer.setLikedUserIds(new ArrayList<>());
        }
        if (answer.getLikedUserIds().contains(userId)) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "user already supported this answer");
        }
        answer.getLikedUserIds().add(userId);
        answer.setLikeCount(safeCount(answer.getLikeCount()) + 1);
    }

    private void incrementCommentLike(QuestionDocument.CommentItem comment, String userId) {
        if (comment.getLikedUserIds() == null) {
            comment.setLikedUserIds(new ArrayList<>());
        }
        if (comment.getLikedUserIds().contains(userId)) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "user already supported this comment");
        }
        comment.getLikedUserIds().add(userId);
        comment.setLikeCount(safeCount(comment.getLikeCount()) + 1);
    }

    private void decrementQuestionLike(QuestionDocument question, String userId) {
        if (!safeList(question.getLikedUserIds()).remove(userId)) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "user has not supported this question");
        }
        question.setLikeCount(Math.max(0, safeCount(question.getLikeCount()) - 1));
    }

    private void decrementAnswerLike(QuestionDocument.AnswerItem answer, String userId) {
        if (!safeList(answer.getLikedUserIds()).remove(userId)) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "user has not supported this answer");
        }
        answer.setLikeCount(Math.max(0, safeCount(answer.getLikeCount()) - 1));
    }

    private void decrementCommentLike(QuestionDocument.CommentItem comment, String userId) {
        if (!safeList(comment.getLikedUserIds()).remove(userId)) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "user has not supported this comment");
        }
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
            throw new JellyStudyException(HttpStatus.FORBIDDEN.value(), message);
        }
    }

    private List<String> defaultList(List<String> values) {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }

    private String defaultText(String value) {
        return value == null ? "" : value;
    }

    private List<String> safeList(List<String> values) {
        return values == null ? new ArrayList<>() : values;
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

    private List<QuestionLeaderboardItem> findPopularQuestionsFromMongo(int limit) {
        Query query = new Query();
        query.addCriteria(Criteria.where("status").is(QuestionStatus.OPEN.name()));
        query.addCriteria(Criteria.where("tags").ne(LOAD_TEST_TAG));
        query.with(Sort.by(Sort.Order.desc("stats.hotScore"), Sort.Order.desc("updatedAt")));
        query.limit(limit);
        List<QuestionDocument> questions = mongoTemplate.find(query, QuestionDocument.class);
        List<QuestionLeaderboardItem> result = new ArrayList<>();
        int rank = 1;
        for (QuestionDocument question : questions) {
            result.add(new QuestionLeaderboardItem(
                    rank++,
                    question.getStats() == null ? 0D : Double.valueOf(safeCount(question.getStats().getHotScore())),
                    question.getUpdatedAt(),
                    question
            ));
        }
        return result;
    }

    private Map<String, QuestionDocument> loadQuestionMap(List<String> questionIds) {
        if (questionIds == null || questionIds.isEmpty()) {
            return Map.of();
        }
        List<QuestionDocument> questions = questionRepository.findAllById(questionIds);
        Map<String, QuestionDocument> questionById = new HashMap<>();
        for (QuestionDocument question : questions) {
            if (question == null || question.getId() == null) {
                continue;
            }
            if (question.getStatus() == QuestionStatus.DELETED || safeList(question.getTags()).contains(LOAD_TEST_TAG)) {
                continue;
            }
            questionById.put(question.getId(), question);
            questionRedisService.cacheQuestion(question);
        }
        return questionById;
    }

    private QuestionDocument evaluateQuestionSafely(QuestionDocument question) {
        try {
            QuestionDocument evaluated = evaluationDubboService.evaluateQuestion(question.getId());
            questionRedisService.cacheQuestion(evaluated);
            return evaluated;
        } catch (RpcException | JellyStudyException exception) {
            log.warn("Failed to auto-evaluate question {}", question.getId(), exception);
            return question;
        }
    }

    private QuestionDocument evaluateAnswerSafely(QuestionDocument question, String answerId) {
        try {
            QuestionDocument evaluated = evaluationDubboService.evaluateAnswer(
                    question.getId(),
                    answerId,
                    new com.jellystudy.mongodb.dto.EvaluateAnswerRequest(com.jellystudy.mongodb.domain.AnswerScoreType.HUNDRED_POINT)
            );
            questionRedisService.cacheQuestion(evaluated);
            return evaluated;
        } catch (RpcException | JellyStudyException exception) {
            log.warn("Failed to auto-evaluate answer {} for question {}", answerId, question.getId(), exception);
            return question;
        }
    }
}
