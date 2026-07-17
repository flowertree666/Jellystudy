package com.jellystudy.mongodb.dto;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GrowthSummaryResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String userId;
    private String userName;
    private Integer totalPoints;
    private Integer level;
    private String title;
    private Integer questionCreatedCount;
    private Integer answerCreatedCount;
    private Integer likedAnswerCount;
    private Integer commentCount;
    private Integer activeDays;
    private String aiSummary;
    private String advantageAnalysis;
    private String improvementAdvice;
    private String learningFocus;
    private List<GrowthKnowledgePointRecommendationResponse> recommendedKnowledgePoints = new ArrayList<>();
    private List<GrowthRecordItem> recentRecords = new ArrayList<>();

    public GrowthSummaryResponse() {
    }

    public GrowthSummaryResponse(
            String userId,
            String userName,
            Integer totalPoints,
            Integer level,
            String title,
            Integer questionCreatedCount,
            Integer answerCreatedCount,
            Integer likedAnswerCount,
            Integer commentCount,
            Integer activeDays,
            String aiSummary,
            String advantageAnalysis,
            String improvementAdvice,
            List<GrowthRecordItem> recentRecords
    ) {
        this.userId = userId;
        this.userName = userName;
        this.totalPoints = totalPoints;
        this.level = level;
        this.title = title;
        this.questionCreatedCount = questionCreatedCount;
        this.answerCreatedCount = answerCreatedCount;
        this.likedAnswerCount = likedAnswerCount;
        this.commentCount = commentCount;
        this.activeDays = activeDays;
        this.aiSummary = aiSummary;
        this.advantageAnalysis = advantageAnalysis;
        this.improvementAdvice = improvementAdvice;
        this.recentRecords = recentRecords == null ? new ArrayList<>() : recentRecords;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Integer getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getQuestionCreatedCount() {
        return questionCreatedCount;
    }

    public void setQuestionCreatedCount(Integer questionCreatedCount) {
        this.questionCreatedCount = questionCreatedCount;
    }

    public Integer getAnswerCreatedCount() {
        return answerCreatedCount;
    }

    public void setAnswerCreatedCount(Integer answerCreatedCount) {
        this.answerCreatedCount = answerCreatedCount;
    }

    public Integer getLikedAnswerCount() {
        return likedAnswerCount;
    }

    public void setLikedAnswerCount(Integer likedAnswerCount) {
        this.likedAnswerCount = likedAnswerCount;
    }

    public Integer getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Integer commentCount) {
        this.commentCount = commentCount;
    }

    public Integer getActiveDays() {
        return activeDays;
    }

    public void setActiveDays(Integer activeDays) {
        this.activeDays = activeDays;
    }

    public String getAiSummary() {
        return aiSummary;
    }

    public void setAiSummary(String aiSummary) {
        this.aiSummary = aiSummary;
    }

    public String getAdvantageAnalysis() {
        return advantageAnalysis;
    }

    public void setAdvantageAnalysis(String advantageAnalysis) {
        this.advantageAnalysis = advantageAnalysis;
    }

    public String getImprovementAdvice() {
        return improvementAdvice;
    }

    public void setImprovementAdvice(String improvementAdvice) {
        this.improvementAdvice = improvementAdvice;
    }

    public String getLearningFocus() {
        return learningFocus;
    }

    public void setLearningFocus(String learningFocus) {
        this.learningFocus = learningFocus;
    }

    public List<GrowthKnowledgePointRecommendationResponse> getRecommendedKnowledgePoints() {
        return recommendedKnowledgePoints;
    }

    public void setRecommendedKnowledgePoints(List<GrowthKnowledgePointRecommendationResponse> recommendedKnowledgePoints) {
        this.recommendedKnowledgePoints = recommendedKnowledgePoints == null ? new ArrayList<>() : recommendedKnowledgePoints;
    }

    public List<GrowthRecordItem> getRecentRecords() {
        return recentRecords;
    }

    public void setRecentRecords(List<GrowthRecordItem> recentRecords) {
        this.recentRecords = recentRecords == null ? new ArrayList<>() : recentRecords;
    }

    public static class GrowthRecordItem implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        private String eventType;
        private Integer pointsDelta;
        private String description;
        private String sourceModule;
        private String questionId;
        private List<String> knowledgePointIds = new ArrayList<>();
        private List<String> knowledgePointNames = new ArrayList<>();
        private LocalDateTime createdAt;

        public GrowthRecordItem() {
        }

        public GrowthRecordItem(String eventType, Integer pointsDelta, String description, LocalDateTime createdAt) {
            this.eventType = eventType;
            this.pointsDelta = pointsDelta;
            this.description = description;
            this.createdAt = createdAt;
        }

        public String getEventType() {
            return eventType;
        }

        public void setEventType(String eventType) {
            this.eventType = eventType;
        }

        public Integer getPointsDelta() {
            return pointsDelta;
        }

        public void setPointsDelta(Integer pointsDelta) {
            this.pointsDelta = pointsDelta;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getSourceModule() {
            return sourceModule;
        }

        public void setSourceModule(String sourceModule) {
            this.sourceModule = sourceModule;
        }

        public String getQuestionId() {
            return questionId;
        }

        public void setQuestionId(String questionId) {
            this.questionId = questionId;
        }

        public List<String> getKnowledgePointIds() {
            return knowledgePointIds;
        }

        public void setKnowledgePointIds(List<String> knowledgePointIds) {
            this.knowledgePointIds = knowledgePointIds == null ? new ArrayList<>() : knowledgePointIds;
        }

        public List<String> getKnowledgePointNames() {
            return knowledgePointNames;
        }

        public void setKnowledgePointNames(List<String> knowledgePointNames) {
            this.knowledgePointNames = knowledgePointNames == null ? new ArrayList<>() : knowledgePointNames;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }
    }
}
