package com.jellystudy.mongodb.dto;

import com.jellystudy.mongodb.domain.AnswerScoreType;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

public class EvaluateAnswerRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "scoreType must not be null")
    private AnswerScoreType scoreType;

    public EvaluateAnswerRequest() {
    }

    public EvaluateAnswerRequest(AnswerScoreType scoreType) {
        this.scoreType = scoreType;
    }

    public AnswerScoreType getScoreType() {
        return scoreType;
    }

    public void setScoreType(AnswerScoreType scoreType) {
        this.scoreType = scoreType;
    }
}
