package com.jellystudy.mongodb.growth.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jellystudy.mongodb.domain.AiGrowthReportDocument;
import com.jellystudy.mongodb.domain.GrowthAccountDocument;
import com.jellystudy.mongodb.domain.QuestionDocument;
import com.jellystudy.mongodb.dto.GrowthKnowledgePointRecommendationResponse;
import com.jellystudy.mongodb.dto.GrowthSummaryResponse;
import com.jellystudy.mongodb.exception.JellyStudyException;
import com.jellystudy.mongodb.growth.config.DeepSeekProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class GrowthAiService {

    private final DeepSeekProperties deepSeekProperties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public GrowthAiService(
            DeepSeekProperties deepSeekProperties,
            ObjectMapper objectMapper,
            RestClient.Builder restClientBuilder
    ) {
        this.deepSeekProperties = deepSeekProperties;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder.baseUrl(trimTrailingSlash(deepSeekProperties.getBaseUrl())).build();
    }

    public boolean isEnabled() {
        return deepSeekProperties.getApiKey() != null && !deepSeekProperties.getApiKey().isBlank();
    }

    public AiGrowthReportDocument buildReport(GrowthAccountDocument account) {
        if (!isEnabled()) {
            AiGrowthReportDocument fallback = new AiGrowthReportDocument();
            fallback.setUserId(account.getUserId());
            fallback.setReportType("SUMMARY");
            fallback.setModelName("local-fallback");
            fallback.setSummary("未配置 DeepSeek API，当前显示基于规则生成的成长总结。");
            fallback.setAdvantageAnalysis("当前总积分为 " + safeInt(account.getTotalPoints()) + "，累计获赞 " + safeInt(account.getLikedAnswerCount()) + " 次，说明已经形成一定的互助贡献。");
            fallback.setImprovementAdvice("建议继续保持回答与评论的稳定输出，并优先围绕已产生正反馈的知识点持续深入。");
            fallback.setCreatedAt(LocalDateTime.now());
            return fallback;
        }

        String systemPrompt = """
                You are an AI coach for a Chinese learning community.
                Analyse the user's recent growth status and return strict JSON only.
                JSON schema:
                {
                  "summary": "简短中文总结",
                  "advantageAnalysis": "简短中文优势分析",
                  "improvementAdvice": "简短中文改进建议"
                }
                Every field must be concise, natural and in Simplified Chinese.
                """;
        String userPrompt = """
                请根据以下成长数据生成分析：
                userId: %s
                totalPoints: %d
                level: %d
                acceptedAnswerCount: %d
                likedAnswerCount: %d
                commentCount: %d
                activeDays: %d
                """.formatted(
                account.getUserId(),
                safeInt(account.getTotalPoints()),
                safeInt(account.getLevel()),
                safeInt(account.getAcceptedAnswerCount()),
                safeInt(account.getLikedAnswerCount()),
                safeInt(account.getCommentCount()),
                safeInt(account.getActiveDays())
        );

        try {
            JsonNode json = callDeepSeekJson(systemPrompt, userPrompt);
            AiGrowthReportDocument report = new AiGrowthReportDocument();
            report.setUserId(account.getUserId());
            report.setReportType("SUMMARY");
            report.setModelName(deepSeekProperties.getModel());
            report.setSummary(clean(json.path("summary").asText()));
            report.setAdvantageAnalysis(clean(json.path("advantageAnalysis").asText()));
            report.setImprovementAdvice(clean(json.path("improvementAdvice").asText()));
            report.setCreatedAt(LocalDateTime.now());
            return report;
        } catch (RestClientException exception) {
            throw new JellyStudyException(HttpStatus.SERVICE_UNAVAILABLE.value(), "failed to call DeepSeek growth analysis service");
        } catch (Exception exception) {
            throw new JellyStudyException(HttpStatus.BAD_GATEWAY.value(), "failed to parse DeepSeek growth analysis response");
        }
    }

    public RecommendationInsightResult enrichRecommendations(
            GrowthAccountDocument account,
            List<GrowthSummaryResponse.GrowthRecordItem> recentRecords,
            List<GrowthKnowledgePointRecommendationResponse> candidates,
            int limit
    ) {
        if (!isEnabled() || candidates == null || candidates.isEmpty()) {
            return RecommendationInsightResult.fallback(candidates);
        }

        String systemPrompt = """
                You are an AI learning path strategist for a Chinese Q&A learning platform.
                Based on the user's recent community behaviour and candidate knowledge points,
                choose the most valuable next learning focuses and explain why.
                Return strict JSON only.
                JSON schema:
                {
                  "learningFocus": "中文学习聚焦建议",
                  "recommendations": [
                    {
                      "knowledgePointId": "候选知识点ID",
                      "reason": "中文推荐理由",
                      "rank": 1
                    }
                  ]
                }
                Use Simplified Chinese for all text fields.
                Only choose from the provided candidate IDs.
                """;

        String userPrompt = """
                用户信息：
                userId=%s
                totalPoints=%d
                level=%d
                answerCreatedCount=%d
                likedAnswerCount=%d
                recentRecords=%s

                候选知识点列表：
                %s

                请返回最适合的学习聚焦建议，并从候选中选出前 %d 个推荐知识点。
                """.formatted(
                account.getUserId(),
                safeInt(account.getTotalPoints()),
                safeInt(account.getLevel()),
                safeInt(account.getAnswerCreatedCount()),
                safeInt(account.getLikedAnswerCount()),
                buildRecentRecordSummary(recentRecords),
                buildRecommendationSummary(candidates),
                Math.max(1, limit)
        );

        try {
            JsonNode json = callDeepSeekJson(systemPrompt, userPrompt);
            String learningFocus = clean(json.path("learningFocus").asText());
            Map<String, GrowthKnowledgePointRecommendationResponse> candidateMap = candidates.stream()
                    .collect(Collectors.toMap(
                            GrowthKnowledgePointRecommendationResponse::getKnowledgePointId,
                            item -> item,
                            (a, b) -> a,
                            LinkedHashMap::new
                    ));

            List<GrowthKnowledgePointRecommendationResponse> refined = new ArrayList<>();
            for (JsonNode item : json.path("recommendations")) {
                String knowledgePointId = clean(item.path("knowledgePointId").asText());
                GrowthKnowledgePointRecommendationResponse existing = candidateMap.remove(knowledgePointId);
                if (existing == null) {
                    continue;
                }
                String reason = clean(item.path("reason").asText());
                if (!reason.isBlank()) {
                    existing.setRecommendationReason(reason);
                }
                refined.add(existing);
            }

            refined.addAll(candidateMap.values());
            refined = refined.stream()
                    .limit(Math.max(1, limit))
                    .collect(Collectors.toList());

            if (learningFocus.isBlank()) {
                learningFocus = fallbackLearningFocus(refined);
            }
            return new RecommendationInsightResult(learningFocus, refined);
        } catch (Exception exception) {
            return RecommendationInsightResult.fallback(candidates);
        }
    }

    public List<QuestionDocument> recommendRelatedQuestions(
            String userId,
            String knowledgePointName,
            List<QuestionDocument> candidates,
            int limit
    ) {
        List<QuestionDocument> safeCandidates = candidates == null ? List.of() : candidates.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(this::questionHotScore).reversed()
                        .thenComparing(QuestionDocument::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
        int safeLimit = Math.max(1, limit);
        if (!isEnabled() || safeCandidates.isEmpty()) {
            return safeCandidates.stream().limit(safeLimit).toList();
        }

        String systemPrompt = """
                You are an AI curator for a Chinese learning community.
                Pick the most relevant questions for a target knowledge point.
                Return strict JSON only.
                JSON schema:
                {
                  "selectedQuestionIds": ["question-id-1", "question-id-2"]
                }
                Only choose from the provided question IDs.
                """;
        String userPrompt = """
                userId=%s
                targetKnowledgePoint=%s
                candidateQuestions=%s

                请从候选问题中选出最适合作为“相关问题推荐”的前 %d 个问题。
                优先考虑与知识点直接相关、热度较高、题意清晰的问题。
                """.formatted(
                userId,
                knowledgePointName == null || knowledgePointName.isBlank() ? "未命名知识点" : knowledgePointName,
                buildQuestionSummary(safeCandidates),
                safeLimit
        );

        try {
            JsonNode json = callDeepSeekJson(systemPrompt, userPrompt);
            List<String> selectedIds = new ArrayList<>();
            for (JsonNode item : json.path("selectedQuestionIds")) {
                String id = clean(item.asText());
                if (!id.isBlank()) {
                    selectedIds.add(id);
                }
            }
            if (selectedIds.isEmpty()) {
                return safeCandidates.stream().limit(safeLimit).toList();
            }
            Map<String, QuestionDocument> questionMap = safeCandidates.stream()
                    .collect(Collectors.toMap(QuestionDocument::getId, item -> item, (a, b) -> a, LinkedHashMap::new));
            List<QuestionDocument> result = new ArrayList<>();
            for (String id : selectedIds) {
                QuestionDocument question = questionMap.remove(id);
                if (question != null) {
                    result.add(question);
                }
            }
            result.addAll(questionMap.values().stream().limit(Math.max(0, safeLimit - result.size())).toList());
            return result.stream().limit(safeLimit).toList();
        } catch (Exception exception) {
            return safeCandidates.stream().limit(safeLimit).toList();
        }
    }

    private JsonNode callDeepSeekJson(String systemPrompt, String userPrompt) {
        String response = restClient.post()
                .uri("/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + deepSeekProperties.getApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "model", deepSeekProperties.getModel(),
                        "temperature", 0.2,
                        "response_format", Map.of("type", "json_object"),
                        "messages", List.of(
                                Map.of("role", "system", "content", systemPrompt),
                                Map.of("role", "user", "content", userPrompt)
                        )
                ))
                .retrieve()
                .body(String.class);

        JsonNode root = readJson(response);
        String content = root.path("choices").path(0).path("message").path("content").asText();
        return readJson(content);
    }

    private JsonNode readJson(String raw) {
        try {
            return objectMapper.readTree(raw);
        } catch (Exception exception) {
            throw new JellyStudyException(HttpStatus.BAD_GATEWAY.value(), "failed to parse DeepSeek response");
        }
    }

    private String buildRecentRecordSummary(List<GrowthSummaryResponse.GrowthRecordItem> recentRecords) {
        if (recentRecords == null || recentRecords.isEmpty()) {
            return "no recent records";
        }
        return recentRecords.stream()
                .limit(8)
                .map(item -> "%s(+%d,%s)".formatted(
                        defaultText(item.getEventType()),
                        item.getPointsDelta() == null ? 0 : item.getPointsDelta(),
                        defaultText(item.getDescription())
                ))
                .collect(Collectors.joining(" | "));
    }

    private String buildRecommendationSummary(List<GrowthKnowledgePointRecommendationResponse> candidates) {
        return candidates.stream()
                .map(item -> """
                        id=%s,name=%s,course=%s,score=%.2f,interactions=%d,signals=%s
                        """.formatted(
                        defaultText(item.getKnowledgePointId()),
                        defaultText(item.getKnowledgePointName()),
                        defaultText(item.getCourseName()),
                        item.getInterestScore() == null ? 0.0 : item.getInterestScore(),
                        item.getInteractionCount() == null ? 0 : item.getInteractionCount(),
                        item.getSourceSignals() == null ? "" : String.join("/", item.getSourceSignals())
                ))
                .collect(Collectors.joining("\n"));
    }

    private String buildQuestionSummary(List<QuestionDocument> questions) {
        return questions.stream()
                .limit(10)
                .map(question -> """
                        id=%s,title=%s,hotScore=%d,answerCount=%d,course=%s,summary=%s
                        """.formatted(
                        defaultText(question.getId()),
                        defaultText(question.getTitle()),
                        questionHotScore(question),
                        questionAnswerCount(question),
                        defaultText(question.getCourseName()),
                        truncate(defaultText(question.getContent()), 70)
                ))
                .collect(Collectors.joining("\n"));
    }

    private String fallbackLearningFocus(List<GrowthKnowledgePointRecommendationResponse> recommendations) {
        if (recommendations == null || recommendations.isEmpty()) {
            return "建议继续保持当前节奏，优先关注最近互动较多的问题主题。";
        }
        return "当前最值得继续深入的主题是 %s，建议围绕该知识点持续展开提问、回答与知识梳理。"
                .formatted(defaultText(recommendations.get(0).getKnowledgePointName()));
    }

    private int questionHotScore(QuestionDocument question) {
        return question == null || question.getStats() == null || question.getStats().getHotScore() == null
                ? 0
                : question.getStats().getHotScore();
    }

    private int questionAnswerCount(QuestionDocument question) {
        return question == null || question.getStats() == null || question.getStats().getAnswerCount() == null
                ? 0
                : question.getStats().getAnswerCount();
    }

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    private String defaultText(String value) {
        return value == null || value.isBlank() ? "" : value;
    }

    private String truncate(String value, int limit) {
        if (value == null) {
            return "";
        }
        return value.length() <= limit ? value : value.substring(0, limit) + "...";
    }

    private String clean(String value) {
        return value == null ? "" : value.replace("\r", "").replace("\n", " ").trim();
    }

    private String trimTrailingSlash(String value) {
        String normalized = value == null ? "" : value.trim();
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    public record RecommendationInsightResult(
            String learningFocus,
            List<GrowthKnowledgePointRecommendationResponse> recommendations
    ) {
        public static RecommendationInsightResult fallback(List<GrowthKnowledgePointRecommendationResponse> candidates) {
            List<GrowthKnowledgePointRecommendationResponse> safeCandidates = candidates == null ? List.of() : candidates;
            String focus = safeCandidates.isEmpty()
                    ? "建议继续保持当前节奏，优先关注最近互动较多的问题主题。"
                    : "当前最值得继续深入的主题是 %s，建议围绕该知识点持续展开提问、回答与知识梳理。"
                    .formatted(safeCandidates.get(0).getKnowledgePointName());
            return new RecommendationInsightResult(focus, safeCandidates);
        }
    }
}
