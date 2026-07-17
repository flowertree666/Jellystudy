package com.jellystudy.mongodb.dto;

import java.io.Serial;
import java.io.Serializable;

public class TopicTreeNodeResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String parentKnowledgePointId;
    private String parentKnowledgePointName;
    private String knowledgePointId;
    private String knowledgePointName;
    private Integer depth;
    private Integer sortOrder;
    private String aiReason;

    public TopicTreeNodeResponse() {
    }

    public TopicTreeNodeResponse(
            String parentKnowledgePointId,
            String parentKnowledgePointName,
            String knowledgePointId,
            String knowledgePointName,
            Integer depth,
            Integer sortOrder,
            String aiReason
    ) {
        this.parentKnowledgePointId = parentKnowledgePointId;
        this.parentKnowledgePointName = parentKnowledgePointName;
        this.knowledgePointId = knowledgePointId;
        this.knowledgePointName = knowledgePointName;
        this.depth = depth;
        this.sortOrder = sortOrder;
        this.aiReason = aiReason;
    }

    public String getParentKnowledgePointId() {
        return parentKnowledgePointId;
    }

    public void setParentKnowledgePointId(String parentKnowledgePointId) {
        this.parentKnowledgePointId = parentKnowledgePointId;
    }

    public String getParentKnowledgePointName() {
        return parentKnowledgePointName;
    }

    public void setParentKnowledgePointName(String parentKnowledgePointName) {
        this.parentKnowledgePointName = parentKnowledgePointName;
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

    public Integer getDepth() {
        return depth;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getAiReason() {
        return aiReason;
    }

    public void setAiReason(String aiReason) {
        this.aiReason = aiReason;
    }
}
