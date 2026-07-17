package com.jellystudy.mongodb.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Document(collection = "topic_tree_nodes")
@CompoundIndexes({
        @CompoundIndex(name = "topic_tree_parent_child_idx", def = "{'parentKnowledgePointId': 1, 'knowledgePointId': 1}", unique = true)
})
public class TopicTreeNodeDocument implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private String id;
    private String parentKnowledgePointId;
    private String parentKnowledgePointName;
    private String knowledgePointId;
    private String knowledgePointName;
    private Integer depth = 1;
    private Integer sortOrder = 0;
    private String generatedBy;
    private String aiReason;
    private LocalDateTime createdAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(String generatedBy) {
        this.generatedBy = generatedBy;
    }

    public String getAiReason() {
        return aiReason;
    }

    public void setAiReason(String aiReason) {
        this.aiReason = aiReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
