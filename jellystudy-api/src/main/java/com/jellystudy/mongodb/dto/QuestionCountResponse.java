package com.jellystudy.mongodb.dto;

import java.io.Serial;
import java.io.Serializable;

public class QuestionCountResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private long totalQuestions;

    public QuestionCountResponse() {
    }

    public QuestionCountResponse(long totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public long getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(long totalQuestions) {
        this.totalQuestions = totalQuestions;
    }
}
