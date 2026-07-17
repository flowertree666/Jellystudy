package com.jellystudy.mongodb.dto;

import java.io.Serializable;

public record LoadTestSummary(
        String batchId,
        long requestedCount,
        long insertedCount,
        long deletedCount,
        int batchSize,
        int knowledgePointCount,
        long elapsedMs,
        String message
) implements Serializable {
}
