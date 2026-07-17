package com.jellystudy.mongodb.question.service;

import com.jellystudy.mongodb.api.KnowledgePointDubboService;
import com.jellystudy.mongodb.api.LoadTestDubboService;
import com.jellystudy.mongodb.domain.KnowledgePointDocument;
import com.jellystudy.mongodb.dto.LoadTestSummary;
import com.jellystudy.mongodb.exception.JellyStudyException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.annotation.DubboService;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@DubboService
@Service
public class LoadTestDubboServiceImpl implements LoadTestDubboService {

    public static final String LOAD_TEST_TOKEN = "JELLY_LOAD_TEST";
    private static final String LOAD_TEST_TAG = "LOAD_TEST";
    private static final int MAX_COUNT = 1_000_000;
    private static final int DEFAULT_KNOWLEDGE_POINT_COUNT = 20;

    private final MongoTemplate mongoTemplate;

    @DubboReference(check = false)
    private KnowledgePointDubboService knowledgePointDubboService;

    public LoadTestDubboServiceImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public LoadTestSummary generateQuestions(String token, int count, int batchSize) {
        assertToken(token);
        int safeCount = Math.max(1, Math.min(count, MAX_COUNT));
        int safeBatchSize = Math.max(100, Math.min(batchSize, 10_000));
        String batchId = "load-" + Instant.now().toEpochMilli();
        long startedAt = System.currentTimeMillis();
        List<KnowledgePointDocument> knowledgePoints = knowledgePointDubboService.ensureLoadTestKnowledgePoints(DEFAULT_KNOWLEDGE_POINT_COUNT);
        MongoCollection<Document> questionCollection = mongoTemplate.getCollection("questions");
        long inserted = 0;

        for (int start = 0; start < safeCount; start += safeBatchSize) {
            int currentBatchSize = Math.min(safeBatchSize, safeCount - start);
            List<Document> batch = new ArrayList<>(currentBatchSize);
            for (int offset = 0; offset < currentBatchSize; offset++) {
                int sequence = start + offset + 1;
                batch.add(buildQuestion(sequence, batchId, knowledgePoints));
            }
            questionCollection.insertMany(batch);
            inserted += batch.size();
        }

        knowledgePointDubboService.refreshQuestionCount(knowledgePoints.stream().map(KnowledgePointDocument::getId).toList());
        long elapsedMs = System.currentTimeMillis() - startedAt;
        return new LoadTestSummary(
                batchId,
                safeCount,
                inserted,
                0,
                safeBatchSize,
                knowledgePoints.size(),
                elapsedMs,
                "load test questions generated"
        );
    }

    @Override
    public LoadTestSummary deleteGeneratedQuestions(String token) {
        assertToken(token);
        long startedAt = System.currentTimeMillis();
        long deleted = mongoTemplate.getCollection("questions")
                .deleteMany(Filters.eq("tags", LOAD_TEST_TAG))
                .getDeletedCount();
        List<KnowledgePointDocument> knowledgePoints = knowledgePointDubboService.findLoadTestKnowledgePoints();
        knowledgePointDubboService.refreshQuestionCount(knowledgePoints.stream().map(KnowledgePointDocument::getId).toList());
        return new LoadTestSummary(
                "",
                0,
                0,
                deleted,
                0,
                knowledgePoints.size(),
                System.currentTimeMillis() - startedAt,
                "load test questions deleted"
        );
    }

    @Override
    public LoadTestSummary countGeneratedQuestions(String token) {
        assertToken(token);
        long startedAt = System.currentTimeMillis();
        long count = mongoTemplate.getCollection("questions")
                .countDocuments(Filters.eq("tags", LOAD_TEST_TAG));
        List<KnowledgePointDocument> knowledgePoints = knowledgePointDubboService.findLoadTestKnowledgePoints();
        return new LoadTestSummary(
                "",
                count,
                count,
                0,
                0,
                knowledgePoints.size(),
                System.currentTimeMillis() - startedAt,
                "load test question count"
        );
    }

    private Document buildQuestion(int sequence, String batchId, List<KnowledgePointDocument> knowledgePoints) {
        KnowledgePointDocument knowledgePoint = knowledgePoints.get(sequence % knowledgePoints.size());
        String knowledgePointId = knowledgePoint.getId();
        String knowledgePointName = knowledgePoint.getName();
        int questionLikeCount = sequence % 97;
        int answerLikeCount = sequence % 53;
        int commentLikeCount = sequence % 31;
        int rootAnswerCount = sequence % 3 == 0 ? 1 : 0;
        int commentCount = sequence % 5 == 0 ? 1 : 0;
        int hotScore = questionLikeCount * 3
                + rootAnswerCount * 5
                + answerLikeCount * 2
                + commentLikeCount
                + commentCount;
        int recommendationScore = hotScore + 3;
        Date now = Date.from(Instant.now().minusSeconds(sequence % 86_400));
        String questionId = new ObjectId().toHexString();

        return new Document("_id", questionId)
                .append("title", "Load Test Question " + sequence)
                .append("content", "Generated to verify high-volume MongoDB read and write behavior.")
                .append("authorId", "load-user-" + (sequence % 1000))
                .append("authorName", "LoadUser" + (sequence % 1000))
                .append("courseId", "")
                .append("courseName", "")
                .append("tags", List.of(LOAD_TEST_TAG, "performance", "generated"))
                .append("knowledgePointIds", List.of(knowledgePointId))
                .append("knowledgePoints", List.of(new Document("knowledgePointId", knowledgePointId)
                        .append("knowledgePointName", knowledgePointName)))
                .append("likedUserIds", List.of())
                .append("likeCount", questionLikeCount)
                .append("answers", buildAnswers(sequence, rootAnswerCount, answerLikeCount))
                .append("comments", buildComments(sequence, questionId, commentCount, commentLikeCount))
                .append("stats", new Document("rootAnswerCount", rootAnswerCount)
                        .append("answerCount", rootAnswerCount)
                        .append("answerReplyCount", 0)
                        .append("commentCount", commentCount)
                        .append("totalSupportCount", questionLikeCount + answerLikeCount + commentLikeCount)
                        .append("hotScore", hotScore)
                        .append("recommendationScore", recommendationScore))
                .append("status", "OPEN")
                .append("createdAt", now)
                .append("updatedAt", now)
                .append("loadTestBatchId", batchId);
    }

    private List<Document> buildAnswers(int sequence, int answerCount, int answerLikeCount) {
        if (answerCount == 0) {
            return List.of();
        }
        String answerId = new ObjectId().toHexString();
        return List.of(new Document("answerId", answerId)
                .append("parentAnswerId", null)
                .append("rootAnswerId", answerId)
                .append("path", "/" + answerId)
                .append("level", 1)
                .append("replyToAnswerId", null)
                .append("replyToAuthorId", null)
                .append("replyToAuthorName", null)
                .append("authorId", "load-answer-user-" + (sequence % 1000))
                .append("authorName", "LoadAnswerUser" + (sequence % 1000))
                .append("content", "Generated answer for load testing.")
                .append("deleted", false)
                .append("likedUserIds", List.of())
                .append("likeCount", answerLikeCount)
                .append("accepted", false)
                .append("createdAt", Date.from(Instant.now().minusSeconds(sequence % 43_200)))
                .append("updatedAt", Date.from(Instant.now().minusSeconds(sequence % 43_200))));
    }

    private List<Document> buildComments(int sequence, String questionId, int commentCount, int commentLikeCount) {
        if (commentCount == 0) {
            return List.of();
        }
        String commentId = new ObjectId().toHexString();
        return List.of(new Document("commentId", commentId)
                .append("targetType", "QUESTION")
                .append("targetId", questionId)
                .append("parentCommentId", null)
                .append("rootCommentId", commentId)
                .append("path", "/" + commentId)
                .append("level", 1)
                .append("authorId", "load-comment-user-" + (sequence % 1000))
                .append("authorName", "LoadCommentUser" + (sequence % 1000))
                .append("content", "Generated comment for load testing.")
                .append("deleted", false)
                .append("likedUserIds", List.of())
                .append("likeCount", commentLikeCount)
                .append("createdAt", Date.from(Instant.now().minusSeconds(sequence % 21_600)))
                .append("updatedAt", Date.from(Instant.now().minusSeconds(sequence % 21_600))));
    }

    private void assertToken(String token) {
        if (!LOAD_TEST_TOKEN.equals(token)) {
            throw new JellyStudyException(HttpStatus.FORBIDDEN.value(), "invalid load test token");
        }
    }
}
