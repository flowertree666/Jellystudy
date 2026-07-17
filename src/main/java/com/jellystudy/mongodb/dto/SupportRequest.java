package com.jellystudy.mongodb.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SupportRequest(
        @NotNull(message = "targetType must not be null")
        SupportTargetType targetType,
        @NotBlank(message = "targetId must not be blank")
        String targetId,
        @NotBlank(message = "userId must not be blank")
        String userId
) {
    public enum SupportTargetType {
        QUESTION,
        ANSWER,
        COMMENT
    }
}
