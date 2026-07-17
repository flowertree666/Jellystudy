package com.jellystudy.mongodb.dto;

public record LoadTestSummary(
        String batchId,
        long requestedCount,
        long insertedCount,
        long deletedCount,
        int batchSize,
        int knowledgePointCount,
        long elapsedMs,
        String message
) {
}
