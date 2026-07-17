package com.jellystudy.mongodb.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "growth_records")
@CompoundIndexes({
        @CompoundIndex(name = "growth_user_created_idx", def = "{'userId': 1, 'createdAt': -1}")
})
public class GrowthRecordDocument implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private String id;
    private String userId;
    private String eventType;
    private Integer pointsDelta;
    private String description;
    private String sourceId;
    private String sourceModule;
    private String questionId;
    private List<String> knowledgePointIds = new ArrayList<>();
    private List<String> knowledgePointNames = new ArrayList<>();
    private LocalDateTime createdAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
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

    public String getSourceId() {
        return sourceId;
    }

    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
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
