package com.jellystudy.mongodb.dto;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class OppositionQuestionAnalysisResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String questionId;
    private Boolean opposition;
    private String status;
    private String aiReason;
    private List<String> positiveKeywords = new ArrayList<>();
    private List<String> negativeKeywords = new ArrayList<>();

    public OppositionQuestionAnalysisResponse() {
    }

    public OppositionQuestionAnalysisResponse(
            String questionId,
            Boolean opposition,
            String status,
            String aiReason,
            List<String> positiveKeywords,
            List<String> negativeKeywords
    ) {
        this.questionId = questionId;
        this.opposition = opposition;
        this.status = status;
        this.aiReason = aiReason;
        this.positiveKeywords = positiveKeywords == null ? new ArrayList<>() : positiveKeywords;
        this.negativeKeywords = negativeKeywords == null ? new ArrayList<>() : negativeKeywords;
    }

    public String getQuestionId() {
        return questionId;
    }

    public void setQuestionId(String questionId) {
        this.questionId = questionId;
    }

    public Boolean getOpposition() {
        return opposition;
    }

    public void setOpposition(Boolean opposition) {
        this.opposition = opposition;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAiReason() {
        return aiReason;
    }

    public void setAiReason(String aiReason) {
        this.aiReason = aiReason;
    }

    public List<String> getPositiveKeywords() {
        return positiveKeywords;
    }

    public void setPositiveKeywords(List<String> positiveKeywords) {
        this.positiveKeywords = positiveKeywords;
    }

    public List<String> getNegativeKeywords() {
        return negativeKeywords;
    }

    public void setNegativeKeywords(List<String> negativeKeywords) {
        this.negativeKeywords = negativeKeywords;
    }
}
