package com.jellystudy.mongodb.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateAnswerRequest(
        @NotBlank(message = "authorId must not be blank")
        String authorId,
        @NotBlank(message = "authorName must not be blank")
        String authorName,
        String parentAnswerId,
        @NotBlank(message = "content must not be blank")
        String content
) {
}
