package com.jellystudy.mongodb.dto;

import com.jellystudy.mongodb.domain.CommentTargetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

public record CreateCommentRequest(
        @NotNull(message = "targetType must not be null")
        CommentTargetType targetType,
        @NotBlank(message = "targetId must not be blank")
        String targetId,
        String parentCommentId,
        @NotBlank(message = "authorId must not be blank")
        String authorId,
        @NotBlank(message = "authorName must not be blank")
        String authorName,
        @NotBlank(message = "content must not be blank")
        String content
) implements Serializable {
}
