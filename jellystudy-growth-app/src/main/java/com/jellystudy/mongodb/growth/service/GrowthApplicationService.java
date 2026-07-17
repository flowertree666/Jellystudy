package com.jellystudy.mongodb.growth.service;

import com.jellystudy.mongodb.api.GrowthDubboService;
import com.jellystudy.mongodb.api.QuestionDubboService;
import com.jellystudy.mongodb.domain.AiGrowthReportDocument;
import com.jellystudy.mongodb.domain.GrowthAccountDocument;
import com.jellystudy.mongodb.domain.GrowthRecordDocument;
import com.jellystudy.mongodb.domain.GrowthTaskDocument;
import com.jellystudy.mongodb.domain.QuestionDocument;
import com.jellystudy.mongodb.dto.GrowthBadgeResponse;
import com.jellystudy.mongodb.dto.GrowthKnowledgePointRecommendationResponse;
import com.jellystudy.mongodb.dto.GrowthLeaderboardItemResponse;
import com.jellystudy.mongodb.dto.GrowthSummaryResponse;
import com.jellystudy.mongodb.dto.GrowthTaskResponse;
import com.jellystudy.mongodb.dto.QuestionViewHistoryItem;
import com.jellystudy.mongodb.exception.JellyStudyException;
import com.jellystudy.mongodb.growth.config.GrowthProperties;
import com.jellystudy.mongodb.growth.repository.AiGrowthReportRepository;
import com.jellystudy.mongodb.growth.repository.GrowthAccountRepository;
import com.jellystudy.mongodb.growth.repository.GrowthRecordRepository;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@DubboService
@Service
public class GrowthApplicationService implements GrowthDubboService {

    private static final int DEFAULT_RECOMMENDATION_LIMIT = 6;
    private static final Map<String, Double> EVENT_WEIGHTS = Map.of(
            "QUESTION_CREATED", 4.5,
            "ANSWER_CREATED", 3.5,
            "ANSWER_LIKED", 2.8,
            "COMMENT_CREATED", 2.0,
            "VIEW", 1.0
    );

    private final GrowthAccountRepository growthAccountRepository;
    private final GrowthRecordRepository growthRecordRepository;
    private final AiGrowthReportRepository aiGrowthReportRepository;
    private final GrowthCacheService growthCacheService;
    private final GrowthAiService growthAiService;
    private final GrowthProperties growthProperties;

    @DubboReference(check = false, timeout = 15000, retries = 0)
    private QuestionDubboService questionDubboService;

    public GrowthApplicationService(
            GrowthAccountRepository growthAccountRepository,
            GrowthRecordRepository growthRecordRepository,
            AiGrowthReportRepository aiGrowthReportRepository,
            GrowthCacheService growthCacheService,
            GrowthAiService growthAiService,
            GrowthProperties growthProperties
    ) {
        this.growthAccountRepository = growthAccountRepository;
        this.growthRecordRepository = growthRecordRepository;
        this.aiGrowthReportRepository = aiGrowthReportRepository;
        this.growthCacheService = growthCacheService;
        this.growthAiService = growthAiService;
        this.growthProperties = growthProperties;
    }

    @Override
    public GrowthSummaryResponse getGrowthSummary(String userId) {
        validateUserId(userId);
        GrowthAccountDocument account = loadOrCreateAccount(userId);
        GrowthSummaryResponse summary = growthCacheService.getSummary(userId)
                .orElseGet(() -> {
                    GrowthSummaryResponse built = buildSummary(account);
                    growthCacheService.cacheSummary(userId, built);
                    return built;
                });
        enrichSummary(account, summary);
        return summary;
    }

    @Override
    public List<GrowthTaskResponse> listTasks(String userId) {
        GrowthAccountDocument account = loadOrCreateAccount(userId);
        List<GrowthTaskResponse> tasks = new ArrayList<>();

        GrowthTaskDocument answerTask = new GrowthTaskDocument();
        answerTask.setUserId(userId);
        answerTask.setTaskCode("daily-answer");
        answerTask.setTaskName("今日回答 2 个问题");
        answerTask.setTaskType("DAILY");
        answerTask.setTargetValue(2);
        answerTask.setCurrentValue(Math.min(2, safeInt(account.getAnswerCreatedCount())));
        answerTask.setRewardPoints(growthProperties.getPoints().getAnswerCreated() * 2);
        answerTask.setStatus(answerTask.getCurrentValue() >= answerTask.getTargetValue() ? "COMPLETED" : "IN_PROGRESS");
        tasks.add(toTaskResponse(answerTask));

        GrowthTaskDocument likeTask = new GrowthTaskDocument();
        likeTask.setUserId(userId);
        likeTask.setTaskCode("weekly-liked");
        likeTask.setTaskName("本周获得 5 个点赞");
        likeTask.setTaskType("WEEKLY");
        likeTask.setTargetValue(5);
        likeTask.setCurrentValue(Math.min(5, safeInt(account.getLikedAnswerCount())));
        likeTask.setRewardPoints(growthProperties.getPoints().getAnswerLiked() * 5);
        likeTask.setStatus(likeTask.getCurrentValue() >= likeTask.getTargetValue() ? "COMPLETED" : "IN_PROGRESS");
        tasks.add(toTaskResponse(likeTask));

        return tasks;
    }

    @Override
    public List<GrowthBadgeResponse> listBadges(String userId) {
        GrowthAccountDocument account = loadOrCreateAccount(userId);
        List<GrowthBadgeResponse> badges = new ArrayList<>();

        badges.add(new GrowthBadgeResponse(
                "question-starter",
                "提问启航者",
                "发布 1 个问题",
                safeInt(account.getQuestionCreatedCount()) >= 1,
                Math.min(1, safeInt(account.getQuestionCreatedCount())),
                1
        ));
        badges.add(new GrowthBadgeResponse(
                "active-answerer",
                "答疑能手",
                "回答 5 个问题",
                safeInt(account.getAnswerCreatedCount()) >= 5,
                Math.min(5, safeInt(account.getAnswerCreatedCount())),
                5
        ));
        badges.add(new GrowthBadgeResponse(
                "liked-helper",
                "优质共建者",
                "获得 10 个点赞",
                safeInt(account.getLikedAnswerCount()) >= 10,
                Math.min(10, safeInt(account.getLikedAnswerCount())),
                10
        ));
        badges.add(new GrowthBadgeResponse(
                "community-rookie",
                "成长新星",
                "累计获得 20 点成长值",
                safeInt(account.getTotalPoints()) >= 20,
                Math.min(20, safeInt(account.getTotalPoints())),
                20
        ));

        return badges;
    }

    @Override
    public List<GrowthLeaderboardItemResponse> getLeaderboard(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 20));
        List<GrowthAccountDocument> accounts = growthAccountRepository.findByOrderByTotalPointsDescUpdatedAtAsc(
                PageRequest.of(0, safeLimit)
        );
        List<GrowthLeaderboardItemResponse> leaderboard = new ArrayList<>();
        for (int i = 0; i < accounts.size(); i++) {
            GrowthAccountDocument account = accounts.get(i);
            leaderboard.add(new GrowthLeaderboardItemResponse(
                    i + 1,
                    account.getUserId(),
                    account.getUserName(),
                    safeInt(account.getTotalPoints()),
                    safeInt(account.getLevel()),
                    defaultText(account.getTitle()),
                    safeInt(account.getAnswerCreatedCount()),
                    safeInt(account.getLikedAnswerCount())
            ));
        }
        return leaderboard;
    }

    @Override
    public GrowthSummaryResponse rebuildAiReport(String userId) {
        validateUserId(userId);
        GrowthAccountDocument account = loadOrCreateAccount(userId);
        AiGrowthReportDocument report = growthAiService.buildReport(account);
        aiGrowthReportRepository.save(report);
        GrowthSummaryResponse summary = buildSummary(account);
        enrichSummary(account, summary);
        growthCacheService.cacheSummary(userId, summary);
        return summary;
    }

    @Override
    public List<GrowthKnowledgePointRecommendationResponse> recommendKnowledgePoints(String userId, int limit) {
        validateUserId(userId);
        GrowthAccountDocument account = loadOrCreateAccount(userId);
        int safeLimit = Math.max(1, Math.min(limit, 10));
        List<GrowthRecordDocument> recentRecords = growthRecordRepository.findByUserIdOrderByCreatedAtDesc(
                userId,
                PageRequest.of(0, 10)
        );
        List<GrowthSummaryResponse.GrowthRecordItem> recordItems = recentRecords.stream().map(this::toRecordItem).toList();
        List<GrowthKnowledgePointRecommendationResponse> ruleRecommendations = computeRecommendations(userId, safeLimit);
        return growthAiService.enrichRecommendations(account, recordItems, ruleRecommendations, safeLimit).recommendations();
    }

    public List<QuestionDocument> recommendRelatedQuestions(String userId, String knowledgePointId, String knowledgePointName, int limit) {
        validateUserId(userId);
        if (!hasText(knowledgePointId)) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "knowledgePointId must not be blank");
        }
        int safeLimit = Math.max(1, Math.min(limit, 8));
        List<QuestionDocument> candidates = collectRelatedQuestionCandidates(userId, knowledgePointId, safeLimit);
        return growthAiService.recommendRelatedQuestions(userId, knowledgePointName, candidates, safeLimit);
    }

    public void applyQuestionCreated(String userId, String userName, String sourceId, String questionId, QuestionDocument question) {
        applyPoints(userId, userName, growthProperties.getPoints().getQuestionCreated(), "QUESTION_CREATED", sourceId, questionId, question);
        GrowthAccountDocument account = loadOrCreateAccount(userId);
        account.setQuestionCreatedCount(safeInt(account.getQuestionCreatedCount()) + 1);
        persistAccount(account);
    }

    public void applyAnswerCreated(String userId, String userName, String sourceId, String questionId, QuestionDocument question) {
        applyPoints(userId, userName, growthProperties.getPoints().getAnswerCreated(), "ANSWER_CREATED", sourceId, questionId, question);
        GrowthAccountDocument account = loadOrCreateAccount(userId);
        account.setAnswerCreatedCount(safeInt(account.getAnswerCreatedCount()) + 1);
        persistAccount(account);
    }

    public void applyAnswerLiked(String userId, int delta, String sourceId, String questionId, QuestionDocument question) {
        if (delta <= 0) {
            return;
        }
        applyPoints(userId, null, growthProperties.getPoints().getAnswerLiked() * delta, "ANSWER_LIKED", sourceId, questionId, question);
        GrowthAccountDocument account = loadOrCreateAccount(userId);
        account.setLikedAnswerCount(safeInt(account.getLikedAnswerCount()) + delta);
        persistAccount(account);
    }

    public void applyCommentCreated(String userId, String userName, String sourceId, String questionId, QuestionDocument question) {
        applyPoints(userId, userName, growthProperties.getPoints().getCommentCreated(), "COMMENT_CREATED", sourceId, questionId, question);
        GrowthAccountDocument account = loadOrCreateAccount(userId);
        account.setCommentCount(safeInt(account.getCommentCount()) + 1);
        persistAccount(account);
    }

    private void applyPoints(
            String userId,
            String userName,
            int points,
            String eventType,
            String sourceId,
            String questionId,
            QuestionDocument question
    ) {
        GrowthAccountDocument account = loadOrCreateAccount(userId);
        account.setUserName(userName == null || userName.isBlank() ? account.getUserName() : userName);
        account.setTotalPoints(safeInt(account.getTotalPoints()) + points);
        account.setWeeklyPoints(safeInt(account.getWeeklyPoints()) + points);
        account.setMonthlyPoints(safeInt(account.getMonthlyPoints()) + points);
        account.setLevel(calculateLevel(account.getTotalPoints()));
        account.setTitle(calculateTitle(account.getLevel()));
        account.setActiveDays(Math.max(1, safeInt(account.getActiveDays())));
        account.setUpdatedAt(LocalDateTime.now());
        growthAccountRepository.save(account);

        GrowthRecordDocument record = new GrowthRecordDocument();
        record.setUserId(userId);
        record.setEventType(eventType);
        record.setPointsDelta(points);
        record.setDescription(buildRecordDescription(eventType, question));
        record.setSourceId(sourceId);
        record.setSourceModule("question-app");
        record.setQuestionId(questionId);
        record.setKnowledgePointIds(extractKnowledgePointIds(question));
        record.setKnowledgePointNames(extractKnowledgePointNames(question));
        record.setCreatedAt(LocalDateTime.now());
        growthRecordRepository.save(record);

        growthCacheService.evictSummary(userId);
        Optional<AiGrowthReportDocument> existingReport = aiGrowthReportRepository.findTopByUserIdOrderByCreatedAtDesc(userId);
        if (existingReport.isEmpty()) {
            aiGrowthReportRepository.save(growthAiService.buildReport(account));
        }
    }

    private GrowthSummaryResponse buildSummary(GrowthAccountDocument account) {
        AiGrowthReportDocument latestReport = aiGrowthReportRepository.findTopByUserIdOrderByCreatedAtDesc(account.getUserId())
                .orElseGet(() -> aiGrowthReportRepository.save(growthAiService.buildReport(account)));

        List<GrowthRecordDocument> recentRecords = growthRecordRepository.findByUserIdOrderByCreatedAtDesc(
                account.getUserId(),
                PageRequest.of(0, 10)
        );

        GrowthSummaryResponse summary = new GrowthSummaryResponse(
                account.getUserId(),
                account.getUserName(),
                safeInt(account.getTotalPoints()),
                safeInt(account.getLevel()),
                defaultText(account.getTitle()),
                safeInt(account.getQuestionCreatedCount()),
                safeInt(account.getAnswerCreatedCount()),
                safeInt(account.getLikedAnswerCount()),
                safeInt(account.getCommentCount()),
                safeInt(account.getActiveDays()),
                latestReport.getSummary(),
                latestReport.getAdvantageAnalysis(),
                latestReport.getImprovementAdvice(),
                recentRecords.stream().map(this::toRecordItem).toList()
        );
        enrichSummary(account, summary);
        return summary;
    }

    private void enrichSummary(GrowthAccountDocument account, GrowthSummaryResponse summary) {
        List<GrowthKnowledgePointRecommendationResponse> ruleRecommendations = computeRecommendations(
                account.getUserId(),
                DEFAULT_RECOMMENDATION_LIMIT
        );
        GrowthAiService.RecommendationInsightResult insight = growthAiService.enrichRecommendations(
                account,
                summary.getRecentRecords(),
                ruleRecommendations,
                DEFAULT_RECOMMENDATION_LIMIT
        );
        summary.setRecommendedKnowledgePoints(insight.recommendations());
        summary.setLearningFocus(insight.learningFocus());
    }

    private List<GrowthKnowledgePointRecommendationResponse> computeRecommendations(String userId, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 10));
        Map<String, RecommendationAccumulator> accumulatorMap = new LinkedHashMap<>();

        List<GrowthRecordDocument> recentRecords = growthRecordRepository.findByUserIdOrderByCreatedAtDesc(
                userId,
                PageRequest.of(0, 50)
        );
        for (GrowthRecordDocument record : recentRecords) {
            QuestionDocument question = resolveQuestion(record);
            if (question != null) {
                addQuestionSignals(accumulatorMap, question, record.getEventType(), record.getCreatedAt(), 1.0);
            } else {
                addRecordSignals(accumulatorMap, record);
            }
        }

        List<QuestionViewHistoryItem> recentViews = questionDubboService.findRecentViewHistory(userId, 20);
        for (QuestionViewHistoryItem historyItem : recentViews) {
            if (historyItem.getQuestion() != null) {
                addQuestionSignals(accumulatorMap, historyItem.getQuestion(), "VIEW", historyItem.getViewedAt(), 0.75);
            }
        }

        return accumulatorMap.values().stream()
                .sorted(Comparator.comparingDouble(RecommendationAccumulator::getScore).reversed()
                        .thenComparing(RecommendationAccumulator::getLastInteractedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(safeLimit)
                .map(this::toRecommendationResponse)
                .toList();
    }

    private void addQuestionSignals(
            Map<String, RecommendationAccumulator> accumulatorMap,
            QuestionDocument question,
            String signal,
            LocalDateTime occurredAt,
            double baseWeight
    ) {
        double weight = baseWeight * eventWeight(signal) * recencyWeight(occurredAt);
        for (QuestionDocument.KnowledgePointRef ref : safeKnowledgePoints(question)) {
            if (ref == null || !hasText(ref.getKnowledgePointId())) {
                continue;
            }
            RecommendationAccumulator accumulator = accumulatorMap.computeIfAbsent(
                    ref.getKnowledgePointId(),
                    key -> new RecommendationAccumulator(ref.getKnowledgePointId(), ref.getKnowledgePointName(), question.getCourseName())
            );
            accumulator.addSignal(signal, weight, occurredAt, ref.getKnowledgePointName(), question.getCourseName());
        }
    }

    private void addRecordSignals(Map<String, RecommendationAccumulator> accumulatorMap, GrowthRecordDocument record) {
        if (record.getKnowledgePointIds() == null || record.getKnowledgePointIds().isEmpty()) {
            return;
        }
        double weight = 0.85 * eventWeight(record.getEventType()) * recencyWeight(record.getCreatedAt());
        for (int i = 0; i < record.getKnowledgePointIds().size(); i++) {
            String knowledgePointId = record.getKnowledgePointIds().get(i);
            if (!hasText(knowledgePointId)) {
                continue;
            }
            String knowledgePointName = i < record.getKnowledgePointNames().size() ? record.getKnowledgePointNames().get(i) : "";
            RecommendationAccumulator accumulator = accumulatorMap.computeIfAbsent(
                    knowledgePointId,
                    key -> new RecommendationAccumulator(knowledgePointId, knowledgePointName, "")
            );
            accumulator.addSignal(record.getEventType(), weight, record.getCreatedAt(), knowledgePointName, "");
        }
    }

    private GrowthKnowledgePointRecommendationResponse toRecommendationResponse(RecommendationAccumulator accumulator) {
        List<String> sourceSignals = new ArrayList<>(accumulator.getSignals());
        String displayName = accumulator.getKnowledgePointName();
        String reason;
        if (sourceSignals.contains("QUESTION_CREATED") || sourceSignals.contains("ANSWER_CREATED")) {
            reason = "你最近围绕 " + displayName + " 持续提问或回答，适合继续展开相关知识树。";
        } else if (sourceSignals.contains("VIEW")) {
            reason = "你最近频繁浏览与 " + displayName + " 相关的问题，可以继续沿着知识树深入。";
        } else {
            reason = "你的近期成长记录与 " + displayName + " 的关联度较高，值得继续深入。";
        }
        return new GrowthKnowledgePointRecommendationResponse(
                accumulator.getKnowledgePointId(),
                displayName,
                defaultText(accumulator.getCourseName()),
                round(accumulator.getScore()),
                accumulator.getInteractionCount(),
                reason,
                sourceSignals,
                accumulator.getLastInteractedAt()
        );
    }

    private GrowthSummaryResponse.GrowthRecordItem toRecordItem(GrowthRecordDocument record) {
        GrowthSummaryResponse.GrowthRecordItem item = new GrowthSummaryResponse.GrowthRecordItem(
                record.getEventType(),
                safeInt(record.getPointsDelta()),
                defaultText(record.getDescription()),
                record.getCreatedAt()
        );
        item.setSourceModule(record.getSourceModule());
        item.setQuestionId(record.getQuestionId());
        item.setKnowledgePointIds(record.getKnowledgePointIds());
        item.setKnowledgePointNames(record.getKnowledgePointNames());
        return item;
    }

    private GrowthTaskResponse toTaskResponse(GrowthTaskDocument task) {
        return new GrowthTaskResponse(
                task.getTaskCode(),
                task.getTaskName(),
                task.getTaskType(),
                task.getCurrentValue(),
                task.getTargetValue(),
                task.getRewardPoints(),
                task.getStatus()
        );
    }

    private List<String> extractKnowledgePointIds(QuestionDocument question) {
        if (question == null || question.getKnowledgePoints() == null) {
            return new ArrayList<>();
        }
        return question.getKnowledgePoints().stream()
                .map(QuestionDocument.KnowledgePointRef::getKnowledgePointId)
                .filter(this::hasText)
                .distinct()
                .toList();
    }

    private List<String> extractKnowledgePointNames(QuestionDocument question) {
        if (question == null || question.getKnowledgePoints() == null) {
            return new ArrayList<>();
        }
        return question.getKnowledgePoints().stream()
                .map(QuestionDocument.KnowledgePointRef::getKnowledgePointName)
                .filter(this::hasText)
                .distinct()
                .toList();
    }

    private List<QuestionDocument.KnowledgePointRef> safeKnowledgePoints(QuestionDocument question) {
        return question == null || question.getKnowledgePoints() == null ? List.of() : question.getKnowledgePoints();
    }

    private QuestionDocument resolveQuestion(GrowthRecordDocument record) {
        if (record == null) {
            return null;
        }
        if (hasText(record.getQuestionId())) {
            try {
                return questionDubboService.findById(record.getQuestionId());
            } catch (Exception ignored) {
                // ignore and try fallback
            }
        }
        if (hasText(record.getSourceId()) && "QUESTION_CREATED".equals(record.getEventType())) {
            try {
                return questionDubboService.findById(record.getSourceId());
            } catch (Exception ignored) {
                return null;
            }
        }
        return null;
    }

    private String buildRecordDescription(String eventType, QuestionDocument question) {
        String topic = question == null || !hasText(question.getTitle()) ? "相关主题" : question.getTitle();
        return switch (eventType) {
            case "QUESTION_CREATED" -> "围绕 " + topic + " 发起提问";
            case "ANSWER_CREATED" -> "围绕 " + topic + " 发表回答";
            case "ANSWER_LIKED" -> "对 " + topic + " 的回答获得认可";
            case "COMMENT_CREATED" -> "围绕 " + topic + " 发表讨论";
            default -> eventType + " reward";
        };
    }

    private double eventWeight(String eventType) {
        return EVENT_WEIGHTS.getOrDefault(eventType, 1.0);
    }

    private double recencyWeight(LocalDateTime occurredAt) {
        if (occurredAt == null) {
            return 1.0;
        }
        long days = Math.max(0, ChronoUnit.DAYS.between(occurredAt.toLocalDate(), LocalDateTime.now().toLocalDate()));
        return Math.max(0.35, 1.0 / (1.0 + days * 0.22));
    }

    private int questionHotScore(QuestionDocument question) {
        return question == null || question.getStats() == null || question.getStats().getHotScore() == null
                ? 0
                : question.getStats().getHotScore();
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private List<QuestionDocument> collectRelatedQuestionCandidates(String userId, String knowledgePointId, int limit) {
        Map<String, QuestionDocument> questions = new LinkedHashMap<>();

        List<GrowthRecordDocument> records = growthRecordRepository.findByUserIdOrderByCreatedAtDesc(
                userId,
                PageRequest.of(0, 40)
        );
        for (GrowthRecordDocument record : records) {
            if (record.getKnowledgePointIds() == null || !record.getKnowledgePointIds().contains(knowledgePointId)) {
                continue;
            }
            QuestionDocument question = resolveQuestion(record);
            if (question != null && hasText(question.getId())) {
                questions.putIfAbsent(question.getId(), question);
            }
        }

        List<QuestionViewHistoryItem> recentViews = questionDubboService.findRecentViewHistory(userId, 20);
        for (QuestionViewHistoryItem historyItem : recentViews) {
            QuestionDocument question = historyItem.getQuestion();
            if (question == null || question.getKnowledgePointIds() == null || !question.getKnowledgePointIds().contains(knowledgePointId)) {
                continue;
            }
            if (hasText(question.getId())) {
                questions.putIfAbsent(question.getId(), question);
            }
        }

        if (questions.isEmpty()) {
            return questionDubboService.findRecommendations().stream()
                    .sorted(Comparator.comparingInt(this::questionHotScore).reversed()
                            .thenComparing(QuestionDocument::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                    .limit(Math.max(limit, 4))
                    .toList();
        }

        return questions.values().stream()
                .sorted(Comparator.comparingInt(this::questionHotScore).reversed()
                        .thenComparing(QuestionDocument::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(Math.max(limit * 2, limit))
                .toList();
    }

    private void validateUserId(String userId) {
        if (!hasText(userId)) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "userId must not be blank");
        }
    }

    private GrowthAccountDocument loadOrCreateAccount(String userId) {
        return growthAccountRepository.findByUserId(userId).orElseGet(() -> {
            GrowthAccountDocument account = new GrowthAccountDocument();
            account.setUserId(userId);
            account.setUserName(userId);
            account.setTotalPoints(0);
            account.setLevel(1);
            account.setTitle("新手贡献者");
            account.setWeeklyPoints(0);
            account.setMonthlyPoints(0);
            account.setAcceptedAnswerCount(0);
            account.setLikedAnswerCount(0);
            account.setCommentCount(0);
            account.setQuestionCreatedCount(0);
            account.setAnswerCreatedCount(0);
            account.setActiveDays(1);
            account.setUpdatedAt(LocalDateTime.now());
            return growthAccountRepository.save(account);
        });
    }

    private void persistAccount(GrowthAccountDocument account) {
        account.setLevel(calculateLevel(account.getTotalPoints()));
        account.setTitle(calculateTitle(account.getLevel()));
        account.setUpdatedAt(LocalDateTime.now());
        growthAccountRepository.save(account);
        growthCacheService.evictSummary(account.getUserId());
    }

    private int calculateLevel(Integer totalPoints) {
        int points = safeInt(totalPoints);
        if (points >= 200) {
            return 5;
        }
        if (points >= 100) {
            return 4;
        }
        if (points >= 50) {
            return 3;
        }
        if (points >= 20) {
            return 2;
        }
        return 1;
    }

    private String calculateTitle(Integer level) {
        return switch (safeInt(level)) {
            case 5 -> "社区之星";
            case 4 -> "学习领航者";
            case 3 -> "优质答主";
            case 2 -> "活跃互助者";
            default -> "新手贡献者";
        };
    }

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    private String defaultText(String value) {
        return value == null || value.isBlank() ? "" : value;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static class RecommendationAccumulator {
        private final String knowledgePointId;
        private final Set<String> signals = new LinkedHashSet<>();
        private String knowledgePointName;
        private String courseName;
        private double score;
        private int interactionCount;
        private LocalDateTime lastInteractedAt;

        private RecommendationAccumulator(String knowledgePointId, String knowledgePointName, String courseName) {
            this.knowledgePointId = knowledgePointId;
            this.knowledgePointName = knowledgePointName == null || knowledgePointName.isBlank() ? "未命名知识点" : knowledgePointName;
            this.courseName = courseName == null ? "" : courseName;
        }

        private void addSignal(String signal, double delta, LocalDateTime occurredAt, String knowledgePointName, String courseName) {
            if (signal != null && !signal.isBlank()) {
                signals.add(signal);
            }
            if ((this.knowledgePointName == null || this.knowledgePointName.isBlank() || "未命名知识点".equals(this.knowledgePointName))
                    && knowledgePointName != null && !knowledgePointName.isBlank()) {
                this.knowledgePointName = knowledgePointName;
            }
            if ((this.courseName == null || this.courseName.isBlank()) && courseName != null && !courseName.isBlank()) {
                this.courseName = courseName;
            }
            this.score += delta;
            this.interactionCount++;
            if (occurredAt != null && (this.lastInteractedAt == null || occurredAt.isAfter(this.lastInteractedAt))) {
                this.lastInteractedAt = occurredAt;
            }
        }

        public String getKnowledgePointId() {
            return knowledgePointId;
        }

        public Set<String> getSignals() {
            return signals;
        }

        public String getKnowledgePointName() {
            return knowledgePointName == null || knowledgePointName.isBlank() ? "未命名知识点" : knowledgePointName;
        }

        public String getCourseName() {
            return courseName;
        }

        public double getScore() {
            return score;
        }

        public int getInteractionCount() {
            return interactionCount;
        }

        public LocalDateTime getLastInteractedAt() {
            return lastInteractedAt;
        }
    }
}
