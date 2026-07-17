package com.jellystudy.mongodb.question.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jellystudy.mongodb.domain.QuestionDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class QuestionRedisService {

    private static final Logger log = LoggerFactory.getLogger(QuestionRedisService.class);
    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.BASIC_ISO_DATE;
    private static final String QUESTION_CACHE_PREFIX = "jellystudy:question:detail:";
    private static final String POPULAR_BUCKET_PREFIX = "jellystudy:question:popular:";
    private static final String VIEW_BUCKET_PREFIX = "jellystudy:question:view:";
    private static final String VIEW_HISTORY_PREFIX = "jellystudy:question:view:history:";
    private static final String LAST_ACTIVITY_KEY = "jellystudy:question:popular:last-activity";
    private static final Duration QUESTION_CACHE_TTL = Duration.ofMinutes(30);
    private static final Duration AGGREGATE_TTL = Duration.ofMinutes(2);
    private static final int POPULAR_WINDOW_DAYS = 7;
    private static final int MOST_VIEWED_WINDOW_DAYS = 3;
    private static final int MAX_RECENT_HISTORY_SIZE = 20;

    static final double VIEW_WEIGHT = 1D;
    static final double QUESTION_SUPPORT_WEIGHT = 8D;
    static final double ANSWER_SUPPORT_WEIGHT = 6D;
    static final double COMMENT_SUPPORT_WEIGHT = 3D;
    static final double ANSWER_CREATED_WEIGHT = 10D;
    static final double COMMENT_CREATED_WEIGHT = 4D;

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public QuestionRedisService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public Optional<QuestionDocument> getCachedQuestion(String questionId) {
        try {
            String payload = redisTemplate.opsForValue().get(questionCacheKey(questionId));
            if (payload == null || payload.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(objectMapper.readValue(payload, QuestionDocument.class));
        } catch (Exception exception) {
            log.warn("Failed to read cached question {}", questionId, exception);
            return Optional.empty();
        }
    }

    public void cacheQuestion(QuestionDocument question) {
        if (question == null || question.getId() == null || question.getId().isBlank()) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(
                    questionCacheKey(question.getId()),
                    objectMapper.writeValueAsString(question),
                    QUESTION_CACHE_TTL
            );
        } catch (JsonProcessingException exception) {
            log.warn("Failed to serialize question {}", question.getId(), exception);
        } catch (Exception exception) {
            log.warn("Failed to cache question {}", question.getId(), exception);
        }
    }

    public void evictQuestion(String questionId) {
        if (questionId == null || questionId.isBlank()) {
            return;
        }
        try {
            redisTemplate.delete(questionCacheKey(questionId));
        } catch (Exception exception) {
            log.warn("Failed to evict cached question {}", questionId, exception);
        }
    }

    public void recordQuestionView(String questionId, String viewerUserId) {
        if (questionId == null || questionId.isBlank()) {
            return;
        }
        try {
            redisTemplate.opsForZSet().incrementScore(viewBucketKey(LocalDate.now()), questionId, 1D);
            redisTemplate.expire(viewBucketKey(LocalDate.now()), Duration.ofDays(MOST_VIEWED_WINDOW_DAYS + 1L));
            incrementPopularScore(questionId, VIEW_WEIGHT);
            if (viewerUserId != null && !viewerUserId.isBlank()) {
                String historyKey = viewHistoryKey(viewerUserId);
                double nowScore = System.currentTimeMillis();
                redisTemplate.opsForZSet().add(historyKey, questionId, nowScore);
                Long size = redisTemplate.opsForZSet().zCard(historyKey);
                if (size != null && size > MAX_RECENT_HISTORY_SIZE) {
                    redisTemplate.opsForZSet().removeRange(historyKey, 0, size - MAX_RECENT_HISTORY_SIZE - 1);
                }
                redisTemplate.expire(historyKey, Duration.ofDays(30));
            }
        } catch (Exception exception) {
            log.warn("Failed to record question view {}", questionId, exception);
        }
    }

    public void incrementPopularScore(String questionId, double delta) {
        if (questionId == null || questionId.isBlank() || delta == 0D) {
            return;
        }
        try {
            redisTemplate.opsForZSet().incrementScore(popularBucketKey(LocalDate.now()), questionId, delta);
            redisTemplate.opsForHash().put(LAST_ACTIVITY_KEY, questionId, String.valueOf(System.currentTimeMillis()));
            redisTemplate.expire(popularBucketKey(LocalDate.now()), Duration.ofDays(POPULAR_WINDOW_DAYS + 1L));
        } catch (Exception exception) {
            log.warn("Failed to update popular score for question {}", questionId, exception);
        }
    }

    public List<RedisQuestionScore> getPopularQuestions(int limit) {
        return readAggregateScores(POPULAR_BUCKET_PREFIX, POPULAR_WINDOW_DAYS, "popular", limit);
    }

    public List<String> getMostViewedQuestionIds(int limit) {
        return readAggregateScores(VIEW_BUCKET_PREFIX, MOST_VIEWED_WINDOW_DAYS, "most-viewed", limit).stream()
                .map(RedisQuestionScore::questionId)
                .toList();
    }

    public List<RedisQuestionHistory> getRecentViewHistory(String viewerUserId, int limit) {
        if (viewerUserId == null || viewerUserId.isBlank()) {
            return List.of();
        }
        int safeLimit = Math.max(1, Math.min(limit, MAX_RECENT_HISTORY_SIZE));
        try {
            Set<ZSetOperations.TypedTuple<String>> tuples = redisTemplate.opsForZSet()
                    .reverseRangeWithScores(viewHistoryKey(viewerUserId), 0, safeLimit - 1L);
            if (tuples == null || tuples.isEmpty()) {
                return List.of();
            }
            List<RedisQuestionHistory> result = new ArrayList<>();
            for (ZSetOperations.TypedTuple<String> tuple : tuples) {
                if (tuple == null || tuple.getValue() == null || tuple.getScore() == null) {
                    continue;
                }
                result.add(new RedisQuestionHistory(
                        tuple.getValue(),
                        LocalDateTime.ofInstant(Instant.ofEpochMilli(tuple.getScore().longValue()), ZoneId.systemDefault())
                ));
            }
            return result;
        } catch (Exception exception) {
            log.warn("Failed to read recent history for viewer {}", viewerUserId, exception);
            return List.of();
        }
    }

    public void removeQuestionFromRedis(String questionId) {
        if (questionId == null || questionId.isBlank()) {
            return;
        }
        evictQuestion(questionId);
        try {
            for (int i = 0; i < POPULAR_WINDOW_DAYS; i++) {
                redisTemplate.opsForZSet().remove(popularBucketKey(LocalDate.now().minusDays(i)), questionId);
            }
            for (int i = 0; i < MOST_VIEWED_WINDOW_DAYS; i++) {
                redisTemplate.opsForZSet().remove(viewBucketKey(LocalDate.now().minusDays(i)), questionId);
            }
            redisTemplate.opsForHash().delete(LAST_ACTIVITY_KEY, questionId);
        } catch (Exception exception) {
            log.warn("Failed to remove question {} from redis structures", questionId, exception);
        }
    }

    private List<RedisQuestionScore> readAggregateScores(String keyPrefix, int windowDays, String suffix, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        try {
            List<String> bucketKeys = bucketKeys(keyPrefix, windowDays);
            if (bucketKeys.isEmpty()) {
                return List.of();
            }
            String aggregateKey = "jellystudy:question:aggregate:" + suffix + ":" + UUID.randomUUID();
            String primaryKey = bucketKeys.getFirst();
            Collection<String> otherKeys = bucketKeys.size() > 1 ? bucketKeys.subList(1, bucketKeys.size()) : List.of();
            redisTemplate.opsForZSet().unionAndStore(primaryKey, otherKeys, aggregateKey);
            redisTemplate.expire(aggregateKey, AGGREGATE_TTL);
            Set<ZSetOperations.TypedTuple<String>> tuples = redisTemplate.opsForZSet()
                    .reverseRangeWithScores(aggregateKey, 0, safeLimit - 1L);
            if (tuples == null || tuples.isEmpty()) {
                return List.of();
            }

            Map<String, LocalDateTime> activityTimeByQuestionId = loadLastActivity(extractQuestionIds(tuples));
            List<RedisQuestionScore> result = new ArrayList<>();
            for (ZSetOperations.TypedTuple<String> tuple : tuples) {
                if (tuple == null || tuple.getValue() == null || tuple.getScore() == null) {
                    continue;
                }
                result.add(new RedisQuestionScore(
                        tuple.getValue(),
                        tuple.getScore(),
                        activityTimeByQuestionId.get(tuple.getValue())
                ));
            }
            return result;
        } catch (Exception exception) {
            log.warn("Failed to read aggregate redis ranking {}", suffix, exception);
            return List.of();
        }
    }

    private Map<String, LocalDateTime> loadLastActivity(List<String> questionIds) {
        Map<String, LocalDateTime> activityTimeByQuestionId = new LinkedHashMap<>();
        if (questionIds.isEmpty()) {
            return activityTimeByQuestionId;
        }
        try {
            List<Object> timestamps = redisTemplate.opsForHash().multiGet(LAST_ACTIVITY_KEY, new ArrayList<>(questionIds));
            for (int i = 0; i < questionIds.size(); i++) {
                Object value = timestamps != null && i < timestamps.size() ? timestamps.get(i) : null;
                if (value == null) {
                    continue;
                }
                try {
                    long epochMillis = Long.parseLong(value.toString());
                    activityTimeByQuestionId.put(
                            questionIds.get(i),
                            LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault())
                    );
                } catch (NumberFormatException ignored) {
                    log.debug("Ignoring malformed last activity timestamp for question {}", questionIds.get(i));
                }
            }
        } catch (Exception exception) {
            log.warn("Failed to read question last activity", exception);
        }
        return activityTimeByQuestionId;
    }

    private List<String> extractQuestionIds(Set<ZSetOperations.TypedTuple<String>> tuples) {
        List<String> ids = new ArrayList<>();
        for (ZSetOperations.TypedTuple<String> tuple : tuples) {
            if (tuple != null && tuple.getValue() != null) {
                ids.add(tuple.getValue());
            }
        }
        return ids;
    }

    private List<String> bucketKeys(String keyPrefix, int windowDays) {
        List<String> keys = new ArrayList<>(windowDays);
        LocalDate today = LocalDate.now();
        for (int i = 0; i < windowDays; i++) {
            keys.add(keyPrefix + today.minusDays(i).format(DAY_FORMATTER));
        }
        return keys;
    }

    private String questionCacheKey(String questionId) {
        return QUESTION_CACHE_PREFIX + questionId;
    }

    private String popularBucketKey(LocalDate day) {
        return POPULAR_BUCKET_PREFIX + day.format(DAY_FORMATTER);
    }

    private String viewBucketKey(LocalDate day) {
        return VIEW_BUCKET_PREFIX + day.format(DAY_FORMATTER);
    }

    private String viewHistoryKey(String viewerUserId) {
        return VIEW_HISTORY_PREFIX + viewerUserId;
    }

    public record RedisQuestionScore(String questionId, Double score, LocalDateTime lastActivityAt) {
    }

    public record RedisQuestionHistory(String questionId, LocalDateTime viewedAt) {
    }
}
