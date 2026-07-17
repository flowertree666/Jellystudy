package com.jellystudy.mongodb.dto;

import com.jellystudy.mongodb.domain.QuestionDocument;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

public class QuestionLeaderboardItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Integer rank;
    private Double score;
    private LocalDateTime lastActivityAt;
    private QuestionDocument question;

    public QuestionLeaderboardItem() {
    }

    public QuestionLeaderboardItem(Integer rank, Double score, LocalDateTime lastActivityAt, QuestionDocument question) {
        this.rank = rank;
        this.score = score;
        this.lastActivityAt = lastActivityAt;
        this.question = question;
    }

    public Integer getRank() {
        return rank;
    }

    public void setRank(Integer rank) {
        this.rank = rank;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public LocalDateTime getLastActivityAt() {
        return lastActivityAt;
    }

    public void setLastActivityAt(LocalDateTime lastActivityAt) {
        this.lastActivityAt = lastActivityAt;
    }

    public QuestionDocument getQuestion() {
        return question;
    }

    public void setQuestion(QuestionDocument question) {
        this.question = question;
    }
}
