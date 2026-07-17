package com.jellystudy.mongodb.dto;

import com.jellystudy.mongodb.domain.QuestionDocument;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class OppositionSummaryResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String questionId;
    private Boolean opposition;
    private String aiReason;
    private String summary;
    private String positiveSummary;
    private String negativeSummary;
    private List<QuestionDocument.AnswerItem> positiveAnswers = new ArrayList<>();
    private List<QuestionDocument.AnswerItem> negativeAnswers = new ArrayList<>();
    private List<QuestionDocument.AnswerItem> neutralAnswers = new ArrayList<>();

    public OppositionSummaryResponse() {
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

    public String getAiReason() {
        return aiReason;
    }

    public void setAiReason(String aiReason) {
        this.aiReason = aiReason;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getPositiveSummary() {
        return positiveSummary;
    }

    public void setPositiveSummary(String positiveSummary) {
        this.positiveSummary = positiveSummary;
    }

    public String getNegativeSummary() {
        return negativeSummary;
    }

    public void setNegativeSummary(String negativeSummary) {
        this.negativeSummary = negativeSummary;
    }

    public List<QuestionDocument.AnswerItem> getPositiveAnswers() {
        return positiveAnswers;
    }

    public void setPositiveAnswers(List<QuestionDocument.AnswerItem> positiveAnswers) {
        this.positiveAnswers = positiveAnswers;
    }

    public List<QuestionDocument.AnswerItem> getNegativeAnswers() {
        return negativeAnswers;
    }

    public void setNegativeAnswers(List<QuestionDocument.AnswerItem> negativeAnswers) {
        this.negativeAnswers = negativeAnswers;
    }

    public List<QuestionDocument.AnswerItem> getNeutralAnswers() {
        return neutralAnswers;
    }

    public void setNeutralAnswers(List<QuestionDocument.AnswerItem> neutralAnswers) {
        this.neutralAnswers = neutralAnswers;
    }
}
