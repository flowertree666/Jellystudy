package com.jellystudy.mongodb.growth.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jellystudy.mongodb.dto.GrowthSummaryResponse;
import com.jellystudy.mongodb.growth.config.GrowthProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
public class GrowthCacheService {

    private static final Logger log = LoggerFactory.getLogger(GrowthCacheService.class);
    private static final String SUMMARY_KEY_PREFIX = "jellystudy:growth:summary:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final GrowthProperties growthProperties;

    public GrowthCacheService(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            GrowthProperties growthProperties
    ) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.growthProperties = growthProperties;
    }

    public Optional<GrowthSummaryResponse> getSummary(String userId) {
        try {
            String payload = redisTemplate.opsForValue().get(summaryKey(userId));
            if (payload == null || payload.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(objectMapper.readValue(payload, GrowthSummaryResponse.class));
        } catch (Exception exception) {
            log.warn("Failed to read growth summary cache for user {}", userId, exception);
            return Optional.empty();
        }
    }

    public void cacheSummary(String userId, GrowthSummaryResponse summary) {
        try {
            redisTemplate.opsForValue().set(
                    summaryKey(userId),
                    objectMapper.writeValueAsString(summary),
                    Duration.ofSeconds(growthProperties.getSummaryCacheTtlSeconds())
            );
        } catch (JsonProcessingException exception) {
            log.warn("Failed to serialize growth summary for user {}", userId, exception);
        } catch (Exception exception) {
            log.warn("Failed to cache growth summary for user {}", userId, exception);
        }
    }

    public void evictSummary(String userId) {
        try {
            redisTemplate.delete(summaryKey(userId));
        } catch (Exception exception) {
            log.warn("Failed to evict growth summary for user {}", userId, exception);
        }
    }

    private String summaryKey(String userId) {
        return SUMMARY_KEY_PREFIX + userId;
    }
}
