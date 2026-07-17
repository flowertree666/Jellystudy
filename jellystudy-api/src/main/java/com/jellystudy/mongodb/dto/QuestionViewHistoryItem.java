package com.jellystudy.mongodb.dto;

import com.jellystudy.mongodb.domain.QuestionDocument;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

public class QuestionViewHistoryItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String viewerUserId;
    private LocalDateTime viewedAt;
    private QuestionDocument question;

    public QuestionViewHistoryItem() {
    }

    public QuestionViewHistoryItem(String viewerUserId, LocalDateTime viewedAt, QuestionDocument question) {
        this.viewerUserId = viewerUserId;
        this.viewedAt = viewedAt;
        this.question = question;
    }

    public String getViewerUserId() {
        return viewerUserId;
    }

    public void setViewerUserId(String viewerUserId) {
        this.viewerUserId = viewerUserId;
    }

    public LocalDateTime getViewedAt() {
        return viewedAt;
    }

    public void setViewedAt(LocalDateTime viewedAt) {
        this.viewedAt = viewedAt;
    }

    public QuestionDocument getQuestion() {
        return question;
    }

    public void setQuestion(QuestionDocument question) {
        this.question = question;
    }
}
