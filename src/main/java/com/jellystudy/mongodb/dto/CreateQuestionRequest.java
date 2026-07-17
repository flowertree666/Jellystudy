package com.jellystudy.mongodb.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record CreateQuestionRequest(
        @NotBlank(message = "title must not be blank")
        String title,
        @NotBlank(message = "content must not be blank")
        String content,
        @NotBlank(message = "authorId must not be blank")
        String authorId,
        @NotBlank(message = "authorName must not be blank")
        String authorName,
        String courseId,
        String courseName,
        List<String> knowledgePointIds,
        List<String> knowledgePointNames,
        List<String> tags
) {
}
