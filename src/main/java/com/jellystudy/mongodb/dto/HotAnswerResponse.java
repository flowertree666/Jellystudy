package com.jellystudy.mongodb.dto;

import java.time.LocalDateTime;

public record HotAnswerResponse(
        String questionId,
        String questionTitle,
        String answerId,
        String answerAuthorId,
        String answerAuthorName,
        String content,
        Integer likeCount,
        LocalDateTime createdAt
) {
}
