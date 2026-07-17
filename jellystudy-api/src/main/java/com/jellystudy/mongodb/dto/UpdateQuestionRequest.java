package com.jellystudy.mongodb.dto;

import com.jellystudy.mongodb.domain.QuestionStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.List;

public record UpdateQuestionRequest(
        @NotBlank(message = "operatorUserId must not be blank")
        String operatorUserId,
        @NotBlank(message = "title must not be blank")
        String title,
        @NotBlank(message = "content must not be blank")
        String content,
        String courseId,
        String courseName,
        List<String> knowledgePointIds,
        List<String> knowledgePointNames,
        List<String> tags,
        @NotNull(message = "status must not be null")
        QuestionStatus status
) implements Serializable {
}
