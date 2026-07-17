package com.jellystudy.mongodb.service;

import com.jellystudy.mongodb.dto.LoadTestSummary;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class LoadTestDataService {

    public static final String LOAD_TEST_TOKEN = "JELLY_LOAD_TEST";
    private static final String LOAD_TEST_TAG = "LOAD_TEST";
    private static final int MAX_COUNT = 1_000_000;
    private static final int DEFAULT_KNOWLEDGE_POINT_COUNT = 20;

    private final MongoTemplate mongoTemplate;

    public LoadTestDataService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public LoadTestSummary generateQuestions(String token, int count, int batchSize) {
        assertToken(token);
        int safeCount = Math.max(1, Math.min(count, MAX_COUNT));
        int safeBatchSize = Math.max(100, Math.min(batchSize, 10_000));
        String batchId = "load-" + Instant.now().toEpochMilli();
        long startedAt = System.currentTimeMillis();
        List<Document> knowledgePoints = ensureKnowledgePoints(DEFAULT_KNOWLEDGE_POINT_COUNT);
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

        refreshLoadTestQuestionCounts(knowledgePoints);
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

    public LoadTestSummary deleteGeneratedQuestions(String token) {
        assertToken(token);
        long startedAt = System.currentTimeMillis();
        long deleted = mongoTemplate.getCollection("questions")
                .deleteMany(Filters.eq("tags", LOAD_TEST_TAG))
                .getDeletedCount();
        List<Document> knowledgePoints = findLoadTestKnowledgePoints();
        refreshLoadTestQuestionCounts(knowledgePoints);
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

    public LoadTestSummary countGeneratedQuestions(String token) {
        assertToken(token);
        long startedAt = System.currentTimeMillis();
        long count = mongoTemplate.getCollection("questions")
                .countDocuments(Filters.eq("tags", LOAD_TEST_TAG));
        List<Document> knowledgePoints = findLoadTestKnowledgePoints();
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


    private Document buildQuestion(int sequence, String batchId, List<Document> knowledgePoints) {
        Document knowledgePoint = knowledgePoints.get(sequence % knowledgePoints.size());
        String knowledgePointId = knowledgePoint.getString("_id");
        String knowledgePointName = knowledgePoint.getString("name");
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
                .append("title", "压力测试问题 " + sequence + "：JellyStudy 百万数据查询验证")
                .append("content", "这是第 " + sequence + " 条压力测试问题，用于验证 MongoDB 大规模文档写入、统计查询和首页展示极限。")
                .append("authorId", "load-user-" + (sequence % 1000))
                .append("authorName", "压力测试用户" + (sequence % 1000))
                .append("courseId", "")
                .append("courseName", "")
                .append("tags", List.of(LOAD_TEST_TAG, "性能测试", "百万数据"))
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
                .append("authorName", "压力回答用户" + (sequence % 1000))
                .append("content", "这是压力测试回答，用于验证回答嵌入结构和高赞回答统计。")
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
                .append("authorName", "压力评论用户" + (sequence % 1000))
                .append("content", "这是压力测试评论，用于验证评论嵌入结构和统计字段。")
                .append("deleted", false)
                .append("likedUserIds", List.of())
                .append("likeCount", commentLikeCount)
                .append("createdAt", Date.from(Instant.now().minusSeconds(sequence % 21_600)))
                .append("updatedAt", Date.from(Instant.now().minusSeconds(sequence % 21_600))));
    }

    private List<Document> ensureKnowledgePoints(int count) {
        MongoCollection<Document> collection = mongoTemplate.getCollection("knowledge_points");
        List<Document> knowledgePoints = new ArrayList<>(count);
        for (int index = 1; index <= count; index++) {
            String code = "LOAD-KP-" + String.format("%03d", index);
            Document existing = collection.find(Filters.eq("code", code)).first();
            if (existing != null) {
                knowledgePoints.add(existing);
                continue;
            }

            Document created = new Document("_id", new ObjectId().toHexString())
                    .append("code", code)
                    .append("name", "压力测试知识点" + index)
                    .append("courseId", "")
                    .append("courseName", "压力测试")
                    .append("description", "百万数据压力测试自动创建的知识点")
                    .append("difficulty", 1 + index % 5)
                    .append("prerequisiteIds", List.of())
                    .append("questionCount", 0)
                    .append("createdAt", new Date())
                    .append("updatedAt", new Date())
                    .append("loadTest", true);
            collection.insertOne(created);
            knowledgePoints.add(created);
        }
        return knowledgePoints;
    }

    private List<Document> findLoadTestKnowledgePoints() {
        return mongoTemplate.getCollection("knowledge_points")
                .find(Filters.eq("loadTest", true))
                .into(new ArrayList<>());
    }

    private void refreshLoadTestQuestionCounts(List<Document> knowledgePoints) {
        MongoCollection<Document> knowledgePointCollection = mongoTemplate.getCollection("knowledge_points");
        MongoCollection<Document> questionCollection = mongoTemplate.getCollection("questions");
        for (Document knowledgePoint : knowledgePoints) {
            String id = knowledgePoint.getString("_id");
            long count = questionCollection.countDocuments(Filters.and(
                    Filters.eq("knowledgePointIds", id),
                    Filters.ne("status", "DELETED")
            ));
            knowledgePointCollection.updateOne(
                    Filters.eq("_id", id),
                    new Document("$set", new Document("questionCount", (int) count).append("updatedAt", new Date()))
            );
        }
    }

    private void assertToken(String token) {
        if (!LOAD_TEST_TOKEN.equals(token)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "invalid load test token");
        }
    }
}
