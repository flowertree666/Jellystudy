package com.jellystudy.mongodb.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Document(collection = "ai_growth_reports")
@CompoundIndexes({
        @CompoundIndex(name = "ai_growth_user_created_idx", def = "{'userId': 1, 'createdAt': -1}")
})
public class AiGrowthReportDocument implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private String id;
    private String userId;
    private String reportType;
    private String summary;
    private String advantageAnalysis;
    private String improvementAdvice;
    private String modelName;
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

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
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

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
