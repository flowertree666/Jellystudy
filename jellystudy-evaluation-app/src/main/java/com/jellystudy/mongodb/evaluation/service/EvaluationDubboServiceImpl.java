package com.jellystudy.mongodb.evaluation.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jellystudy.mongodb.api.EvaluationDubboService;
import com.jellystudy.mongodb.domain.AnswerScoreType;
import com.jellystudy.mongodb.domain.DifficultyLevel;
import com.jellystudy.mongodb.domain.EvaluationRecordDocument;
import com.jellystudy.mongodb.domain.EvaluationTargetType;
import com.jellystudy.mongodb.domain.QuestionDocument;
import com.jellystudy.mongodb.domain.QuestionStatus;
import com.jellystudy.mongodb.dto.EvaluateAnswerRequest;
import com.jellystudy.mongodb.evaluation.config.DeepSeekProperties;
import com.jellystudy.mongodb.evaluation.repository.EvaluationRecordRepository;
import com.jellystudy.mongodb.evaluation.repository.QuestionRepository;
import com.jellystudy.mongodb.exception.JellyStudyException;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@DubboService
@Service
public class EvaluationDubboServiceImpl implements EvaluationDubboService {

    private final QuestionRepository questionRepository;
    private final EvaluationRecordRepository evaluationRecordRepository;
    private final DeepSeekProperties deepSeekProperties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public EvaluationDubboServiceImpl(
            QuestionRepository questionRepository,
            EvaluationRecordRepository evaluationRecordRepository,
            DeepSeekProperties deepSeekProperties,
            ObjectMapper objectMapper,
            RestClient.Builder restClientBuilder
    ) {
        this.questionRepository = questionRepository;
        this.evaluationRecordRepository = evaluationRecordRepository;
        this.deepSeekProperties = deepSeekProperties;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder.baseUrl(trimTrailingSlash(deepSeekProperties.getBaseUrl())).build();
    }

    @Override
    public QuestionDocument evaluateQuestion(String questionId) {
        QuestionDocument question = loadQuestion(questionId);
        LlmQuestionEvaluation llmResult = requestQuestionEvaluation(question);
        LocalDateTime now = LocalDateTime.now();

        EvaluationRecordDocument record = new EvaluationRecordDocument();
        record.setTargetType(EvaluationTargetType.QUESTION);
        record.setQuestionId(question.getId());
        record.setModel(deepSeekProperties.getModel());
        record.setExtractedKnowledgePoints(llmResult.knowledgePoints());
        record.setDifficultyLevel(llmResult.difficultyLevel());
        record.setRationale(llmResult.rationale());
        record.setRawResponse(llmResult.rawResponse());
        record.setCreatedAt(now);
        EvaluationRecordDocument savedRecord = evaluationRecordRepository.save(record);

        QuestionDocument.QuestionEvaluationResult evaluation = new QuestionDocument.QuestionEvaluationResult();
        evaluation.setRecordId(savedRecord.getId());
        evaluation.setModel(savedRecord.getModel());
        evaluation.setExtractedKnowledgePoints(savedRecord.getExtractedKnowledgePoints());
        evaluation.setDifficultyLevel(savedRecord.getDifficultyLevel());
        evaluation.setRationale(savedRecord.getRationale());
        evaluation.setEvaluatedAt(now);

        question.setEvaluation(evaluation);
        question.setUpdatedAt(now);
        return questionRepository.save(question);
    }

    @Override
    public QuestionDocument evaluateAnswer(String questionId, String answerId, EvaluateAnswerRequest request) {
        QuestionDocument question = loadQuestion(questionId);
        QuestionDocument.AnswerItem answer = getAnswer(question, answerId);
        if (Boolean.TRUE.equals(answer.getDeleted())) {
            throw new JellyStudyException(HttpStatus.BAD_REQUEST.value(), "cannot evaluate a deleted answer");
        }

        AnswerScoreType scoreType = AnswerScoreType.HUNDRED_POINT;
        LlmAnswerEvaluation llmResult = requestAnswerEvaluation(question, answer, scoreType);
        LocalDateTime now = LocalDateTime.now();

        EvaluationRecordDocument record = new EvaluationRecordDocument();
        record.setTargetType(EvaluationTargetType.ANSWER);
        record.setQuestionId(question.getId());
        record.setAnswerId(answer.getAnswerId());
        record.setModel(deepSeekProperties.getModel());
        record.setScoreType(scoreType);
        record.setScore(clampScore(scoreType, llmResult.score()));
        record.setRationale(llmResult.rationale());
        record.setRawResponse(llmResult.rawResponse());
        record.setCreatedAt(now);
        EvaluationRecordDocument savedRecord = evaluationRecordRepository.save(record);

        QuestionDocument.AnswerEvaluationResult evaluation = new QuestionDocument.AnswerEvaluationResult();
        evaluation.setRecordId(savedRecord.getId());
        evaluation.setModel(savedRecord.getModel());
        evaluation.setScoreType(savedRecord.getScoreType());
        evaluation.setScore(savedRecord.getScore());
        evaluation.setRationale(savedRecord.getRationale());
        evaluation.setEvaluatedAt(now);

        answer.setEvaluation(evaluation);
        answer.setUpdatedAt(now);
        question.setUpdatedAt(now);
        return questionRepository.save(question);
    }

    @Override
    public String generateAnswer(String questionId) {
        QuestionDocument question = loadQuestion(questionId);
        return requestAiAnswer(question);
    }

    @Override
    public List<EvaluationRecordDocument> listQuestionRecords(String questionId, int limit) {
        loadQuestion(questionId);
        return evaluationRecordRepository.findByQuestionIdAndTargetTypeOrderByCreatedAtDesc(
                questionId,
                EvaluationTargetType.QUESTION,
                PageRequest.of(0, safeLimit(limit))
        );
    }

    @Override
    public List<EvaluationRecordDocument> listAnswerRecords(String questionId, String answerId, int limit) {
        QuestionDocument question = loadQuestion(questionId);
        getAnswer(question, answerId);
        return evaluationRecordRepository.findByQuestionIdAndAnswerIdAndTargetTypeOrderByCreatedAtDesc(
                questionId,
                answerId,
                EvaluationTargetType.ANSWER,
                PageRequest.of(0, safeLimit(limit))
        );
    }

    private QuestionDocument loadQuestion(String questionId) {
        QuestionDocument question = questionRepository.findById(questionId)
                .orElseThrow(() -> new JellyStudyException(HttpStatus.NOT_FOUND.value(), "question not found"));
        if (question.getStatus() == QuestionStatus.DELETED) {
            throw new JellyStudyException(HttpStatus.NOT_FOUND.value(), "question not found");
        }
        return question;
    }

    private QuestionDocument.AnswerItem getAnswer(QuestionDocument question, String answerId) {
        return question.getAnswers().stream()
                .filter(item -> Objects.equals(item.getAnswerId(), answerId))
                .findFirst()
                .orElseThrow(() -> new JellyStudyException(HttpStatus.NOT_FOUND.value(), "answer not found"));
    }

    private LlmQuestionEvaluation requestQuestionEvaluation(QuestionDocument question) {
        String systemPrompt = """
                你是一名学习问答评测助手。
                请从问题中抽取知识点并评估难度。
                只返回严格 JSON，不要输出 Markdown。
                JSON schema:
                {
                  "knowledgePoints": ["知识点1", "知识点2"],
                  "difficultyLevel": "EASY|MEDIUM|HARD",
                  "rationale": "120字以内中文说明"
                }
                请抽取 1 到 5 个简洁的中文知识点。
                """;
        String userPrompt = """
                请评测以下问题：
                标题：%s
                内容：%s
                已有关联知识点：%s
                """.formatted(
                defaultText(question.getTitle()),
                defaultText(question.getContent()),
                joinKnowledgePointNames(question)
        );

        String content = callDeepSeek(systemPrompt, userPrompt);
        try {
            JsonNode root = objectMapper.readTree(extractJson(content));
            Set<String> knowledgePoints = new LinkedHashSet<>();
            JsonNode pointsNode = root.path("knowledgePoints");
            if (pointsNode.isArray()) {
                for (JsonNode node : pointsNode) {
                    String value = cleanText(node.asText());
                    if (!value.isBlank()) {
                        knowledgePoints.add(value);
                    }
                }
            }
            List<String> extracted = knowledgePoints.stream().limit(5).toList();
            if (extracted.isEmpty()) {
                extracted = List.of("Unclassified knowledge point");
            }
            DifficultyLevel difficultyLevel = parseDifficulty(root.path("difficultyLevel").asText());
            String rationale = cleanText(root.path("rationale").asText());
            return new LlmQuestionEvaluation(extracted, difficultyLevel, rationale, content);
        } catch (Exception exception) {
            throw new JellyStudyException(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    "failed to parse DeepSeek question evaluation response"
            );
        }
    }

    private LlmAnswerEvaluation requestAnswerEvaluation(
            QuestionDocument question,
            QuestionDocument.AnswerItem answer,
            AnswerScoreType scoreType
    ) {
        String rangeText = "0 to 100 points, use an integer";
        String systemPrompt = """
                你是一名学习问答评分助手。
                请结合问题上下文对回答进行评分。
                只返回严格 JSON，不要输出 Markdown。
                JSON schema:
                {
                  "score": 0,
                  "rationale": "120字以内中文说明"
                }
                评分范围：%s
                重点关注正确性、完整性、相关性和表达清晰度。
                """.formatted(rangeText);
        String userPrompt = """
                请评测以下回答：
                问题标题：%s
                问题内容：%s
                回答内容：%s
                """.formatted(
                defaultText(question.getTitle()),
                defaultText(question.getContent()),
                defaultText(answer.getContent())
        );

        String content = callDeepSeek(systemPrompt, userPrompt);
        try {
            JsonNode root = objectMapper.readTree(extractJson(content));
            double score = root.path("score").asDouble(0D);
            String rationale = cleanText(root.path("rationale").asText());
            return new LlmAnswerEvaluation(score, rationale, content);
        } catch (Exception exception) {
            throw new JellyStudyException(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    "failed to parse DeepSeek answer evaluation response"
            );
        }
    }

    private String requestAiAnswer(QuestionDocument question) {
        String systemPrompt = """
                你是一名学习辅导助教。
                请直接、准确、清晰地回答学生问题。
                回答应当尽量实用、易懂，必要时可以给出简短步骤或例子。
                请使用中文回答，不要输出 Markdown 代码块。
                """;
        String userPrompt = """
                请用中文回答下面这个学生问题。
                标题：%s
                内容：%s
                相关知识点：%s
                """.formatted(
                defaultText(question.getTitle()),
                defaultText(question.getContent()),
                joinKnowledgePointNames(question)
        );

        String content = callDeepSeekText(systemPrompt, userPrompt);
        String answer = cleanGeneratedAnswer(content);
        if (answer.isBlank()) {
            throw new JellyStudyException(
                    HttpStatus.BAD_GATEWAY.value(),
                    "DeepSeek returned an empty AI answer"
            );
        }
        return answer;
    }

    private String callDeepSeek(String systemPrompt, String userPrompt) {
        if (deepSeekProperties.getApiKey() == null || deepSeekProperties.getApiKey().isBlank()) {
            throw new JellyStudyException(HttpStatus.SERVICE_UNAVAILABLE.value(), "DeepSeek API key is not configured");
        }

        Map<String, Object> requestBody = Map.of(
                "model", deepSeekProperties.getModel(),
                "temperature", 0.1,
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                )
        );

        try {
            String response = restClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + deepSeekProperties.getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);
            JsonNode root = objectMapper.readTree(response);
            JsonNode contentNode = root.path("choices").path(0).path("message").path("content");
            String content = contentNode.asText();
            if (content == null || content.isBlank()) {
                throw new JellyStudyException(HttpStatus.BAD_GATEWAY.value(), "DeepSeek returned an empty response");
            }
            return content;
        } catch (JellyStudyException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new JellyStudyException(HttpStatus.SERVICE_UNAVAILABLE.value(), "failed to call DeepSeek evaluation service");
        } catch (Exception exception) {
            throw new JellyStudyException(HttpStatus.BAD_GATEWAY.value(), "failed to read DeepSeek evaluation response");
        }
    }

    private String callDeepSeekText(String systemPrompt, String userPrompt) {
        if (deepSeekProperties.getApiKey() == null || deepSeekProperties.getApiKey().isBlank()) {
            throw new JellyStudyException(HttpStatus.SERVICE_UNAVAILABLE.value(), "DeepSeek API key is not configured");
        }

        Map<String, Object> requestBody = Map.of(
                "model", deepSeekProperties.getModel(),
                "temperature", 0.4,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                )
        );

        try {
            String response = restClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + deepSeekProperties.getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);
            JsonNode root = objectMapper.readTree(response);
            JsonNode contentNode = root.path("choices").path(0).path("message").path("content");
            String content = contentNode.asText();
            if (content == null || content.isBlank()) {
                throw new JellyStudyException(HttpStatus.BAD_GATEWAY.value(), "DeepSeek returned an empty response");
            }
            return content;
        } catch (JellyStudyException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new JellyStudyException(HttpStatus.SERVICE_UNAVAILABLE.value(), "failed to call DeepSeek answer service");
        } catch (Exception exception) {
            throw new JellyStudyException(HttpStatus.BAD_GATEWAY.value(), "failed to read DeepSeek answer response");
        }
    }

    private DifficultyLevel parseDifficulty(String value) {
        if (value == null || value.isBlank()) {
            return DifficultyLevel.MEDIUM;
        }
        try {
            return DifficultyLevel.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return DifficultyLevel.MEDIUM;
        }
    }

    private double clampScore(AnswerScoreType scoreType, double score) {
        return Math.max(0D, Math.min(100D, Math.rint(score)));
    }

    private int safeLimit(int limit) {
        return Math.max(1, Math.min(limit, 50));
    }

    private String extractJson(String content) {
        String normalized = defaultText(content).trim();
        if (normalized.startsWith("```")) {
            int firstBreak = normalized.indexOf('\n');
            int lastFence = normalized.lastIndexOf("```");
            if (firstBreak >= 0 && lastFence > firstBreak) {
                normalized = normalized.substring(firstBreak + 1, lastFence).trim();
            }
        }
        return normalized;
    }

    private String joinKnowledgePointNames(QuestionDocument question) {
        List<QuestionDocument.KnowledgePointRef> knowledgePoints = question.getKnowledgePoints();
        if (knowledgePoints == null || knowledgePoints.isEmpty()) {
            return "none";
        }

        List<String> names = new ArrayList<>();
        for (QuestionDocument.KnowledgePointRef item : knowledgePoints) {
            if (item != null && item.getKnowledgePointName() != null && !item.getKnowledgePointName().isBlank()) {
                names.add(item.getKnowledgePointName());
            }
        }
        return names.isEmpty() ? "none" : String.join(", ", names);
    }

    private String cleanText(String value) {
        return defaultText(value).replace("\r", "").replace("\n", " ").trim();
    }

    private String cleanGeneratedAnswer(String value) {
        String normalized = defaultText(value).trim();
        if (normalized.startsWith("```")) {
            int firstBreak = normalized.indexOf('\n');
            int lastFence = normalized.lastIndexOf("```");
            if (firstBreak >= 0 && lastFence > firstBreak) {
                normalized = normalized.substring(firstBreak + 1, lastFence).trim();
            }
        }
        return normalized.replace("\r", "").trim();
    }

    private String defaultText(String value) {
        return value == null ? "" : value;
    }

    private String trimTrailingSlash(String value) {
        String normalized = defaultText(value).trim();
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private record LlmQuestionEvaluation(
            List<String> knowledgePoints,
            DifficultyLevel difficultyLevel,
            String rationale,
            String rawResponse
    ) {
    }

    private record LlmAnswerEvaluation(
            double score,
            String rationale,
            String rawResponse
    ) {
    }
}
