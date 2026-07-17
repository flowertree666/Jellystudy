package com.jellystudy.mongodb.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;
import java.util.List;

public record CreateKnowledgePointRequest(
        @NotBlank(message = "code must not be blank")
        String code,
        @NotBlank(message = "name must not be blank")
        String name,
        @NotBlank(message = "courseId must not be blank")
        String courseId,
        @NotBlank(message = "courseName must not be blank")
        String courseName,
        @NotBlank(message = "description must not be blank")
        String description,
        @Min(value = 1, message = "difficulty must be at least 1")
        @Max(value = 5, message = "difficulty must be at most 5")
        Integer difficulty,
        List<String> prerequisiteIds
) implements Serializable {
}
