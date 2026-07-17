package com.jellystudy.mongodb.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

public record SupportRequest(
        @NotNull(message = "targetType must not be null")
        SupportTargetType targetType,
        @NotBlank(message = "targetId must not be blank")
        String targetId,
        @NotBlank(message = "userId must not be blank")
        String userId
) implements Serializable {
    public enum SupportTargetType implements Serializable {
        QUESTION,
        ANSWER,
        COMMENT
    }
}
