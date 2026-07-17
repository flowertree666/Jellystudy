package com.jellystudy.mongodb.dto;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

public class HotAnswerResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String questionId;
    private String questionTitle;
    private String answerId;
    private String answerAuthorId;
    private String answerAuthorName;
    private String content;
    private Integer likeCount;
    private LocalDateTime createdAt;

    public HotAnswerResponse() {
    }

    public HotAnswerResponse(
            String questionId,
            String questionTitle,
            String answerId,
            String answerAuthorId,
            String answerAuthorName,
            String content,
            Integer likeCount,
            LocalDateTime createdAt
    ) {
        this.questionId = questionId;
        this.questionTitle = questionTitle;
        this.answerId = answerId;
        this.answerAuthorId = answerAuthorId;
        this.answerAuthorName = answerAuthorName;
        this.content = content;
        this.likeCount = likeCount;
        this.createdAt = createdAt;
    }

    public String getQuestionId() {
        return questionId;
    }

    public void setQuestionId(String questionId) {
        this.questionId = questionId;
    }

    public String getQuestionTitle() {
        return questionTitle;
    }

    public void setQuestionTitle(String questionTitle) {
        this.questionTitle = questionTitle;
    }

    public String getAnswerId() {
        return answerId;
    }

    public void setAnswerId(String answerId) {
        this.answerId = answerId;
    }

    public String getAnswerAuthorId() {
        return answerAuthorId;
    }

    public void setAnswerAuthorId(String answerAuthorId) {
        this.answerAuthorId = answerAuthorId;
    }

    public String getAnswerAuthorName() {
        return answerAuthorName;
    }

    public void setAnswerAuthorName(String answerAuthorName) {
        this.answerAuthorName = answerAuthorName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
