package com.jellystudy.mongodb.dto;

import java.time.LocalDateTime;

public record GrowthEventMessage(
        String eventType,
        String sourceId,
        String questionId,
        String targetOwnerUserId,
        String actorUserId,
        String actorUserName,
        int delta,
        LocalDateTime occurredAt
) {
}
