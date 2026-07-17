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

@Document(collection = "evaluation_records")
@CompoundIndexes({
        @CompoundIndex(name = "question_record_idx", def = "{'questionId': 1, 'createdAt': -1}"),
        @CompoundIndex(name = "answer_record_idx", def = "{'questionId': 1, 'answerId': 1, 'createdAt': -1}")
})
public class EvaluationRecordDocument implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private String id;
    private EvaluationTargetType targetType;
    private String questionId;
    private String answerId;
    private String model;
    private List<String> extractedKnowledgePoints = new ArrayList<>();
    private DifficultyLevel difficultyLevel;
    private AnswerScoreType scoreType;
    private Double score;
    private String rationale;
    private String rawResponse;
    private LocalDateTime createdAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public EvaluationTargetType getTargetType() {
        return targetType;
    }

    public void setTargetType(EvaluationTargetType targetType) {
        this.targetType = targetType;
    }

    public String getQuestionId() {
        return questionId;
    }

    public void setQuestionId(String questionId) {
        this.questionId = questionId;
    }

    public String getAnswerId() {
        return answerId;
    }

    public void setAnswerId(String answerId) {
        this.answerId = answerId;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<String> getExtractedKnowledgePoints() {
        return extractedKnowledgePoints;
    }

    public void setExtractedKnowledgePoints(List<String> extractedKnowledgePoints) {
        this.extractedKnowledgePoints = extractedKnowledgePoints;
    }

    public DifficultyLevel getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(DifficultyLevel difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public AnswerScoreType getScoreType() {
        return scoreType;
    }

    public void setScoreType(AnswerScoreType scoreType) {
        this.scoreType = scoreType;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public String getRationale() {
        return rationale;
    }

    public void setRationale(String rationale) {
        this.rationale = rationale;
    }

    public String getRawResponse() {
        return rawResponse;
    }

    public void setRawResponse(String rawResponse) {
        this.rawResponse = rawResponse;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
