package com.jellystudy.mongodb.dto;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GrowthKnowledgePointRecommendationResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String knowledgePointId;
    private String knowledgePointName;
    private String courseName;
    private Double interestScore;
    private Integer interactionCount;
    private String recommendationReason;
    private List<String> sourceSignals = new ArrayList<>();
    private LocalDateTime lastInteractedAt;

    public GrowthKnowledgePointRecommendationResponse() {
    }

    public GrowthKnowledgePointRecommendationResponse(
            String knowledgePointId,
            String knowledgePointName,
            String courseName,
            Double interestScore,
            Integer interactionCount,
            String recommendationReason,
            List<String> sourceSignals,
            LocalDateTime lastInteractedAt
    ) {
        this.knowledgePointId = knowledgePointId;
        this.knowledgePointName = knowledgePointName;
        this.courseName = courseName;
        this.interestScore = interestScore;
        this.interactionCount = interactionCount;
        this.recommendationReason = recommendationReason;
        this.sourceSignals = sourceSignals == null ? new ArrayList<>() : sourceSignals;
        this.lastInteractedAt = lastInteractedAt;
    }

    public String getKnowledgePointId() {
        return knowledgePointId;
    }

    public void setKnowledgePointId(String knowledgePointId) {
        this.knowledgePointId = knowledgePointId;
    }

    public String getKnowledgePointName() {
        return knowledgePointName;
    }

    public void setKnowledgePointName(String knowledgePointName) {
        this.knowledgePointName = knowledgePointName;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public Double getInterestScore() {
        return interestScore;
    }

    public void setInterestScore(Double interestScore) {
        this.interestScore = interestScore;
    }

    public Integer getInteractionCount() {
        return interactionCount;
    }

    public void setInteractionCount(Integer interactionCount) {
        this.interactionCount = interactionCount;
    }

    public String getRecommendationReason() {
        return recommendationReason;
    }

    public void setRecommendationReason(String recommendationReason) {
        this.recommendationReason = recommendationReason;
    }

    public List<String> getSourceSignals() {
        return sourceSignals;
    }

    public void setSourceSignals(List<String> sourceSignals) {
        this.sourceSignals = sourceSignals == null ? new ArrayList<>() : sourceSignals;
    }

    public LocalDateTime getLastInteractedAt() {
        return lastInteractedAt;
    }

    public void setLastInteractedAt(LocalDateTime lastInteractedAt) {
        this.lastInteractedAt = lastInteractedAt;
    }
}
