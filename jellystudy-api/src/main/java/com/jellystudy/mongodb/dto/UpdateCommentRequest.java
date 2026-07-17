package com.jellystudy.mongodb.dto;

import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;

public record UpdateCommentRequest(
        @NotBlank(message = "operatorUserId must not be blank")
        String operatorUserId,
        @NotBlank(message = "content must not be blank")
        String content
) implements Serializable {
}
