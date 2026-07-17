package com.jellystudy.mongodb.opposition.service;

import com.jellystudy.mongodb.api.OppositionChallengeDubboService;
import com.jellystudy.mongodb.api.QuestionDubboService;
import com.jellystudy.mongodb.domain.OppositionQuestionDocument;
import com.jellystudy.mongodb.domain.QuestionDocument;
import com.jellystudy.mongodb.dto.OppositionQuestionAnalysisResponse;
import com.jellystudy.mongodb.dto.OppositionSummaryResponse;
import com.jellystudy.mongodb.opposition.config.DeepSeekProperties;
import com.jellystudy.mongodb.opposition.repository.OppositionQuestionRepository;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@DubboService
@Service
public class OppositionApplicationService implements OppositionChallengeDubboService {

    private final OppositionQuestionRepository oppositionQuestionRepository;
    private final DeepSeekProperties deepSeekProperties;

    @DubboReference(check = false, timeout = 15000, retries = 0)
    private QuestionDubboService questionDubboService;

    public OppositionApplicationService(
            OppositionQuestionRepository oppositionQuestionRepository,
            DeepSeekProperties deepSeekProperties
    ) {
        this.oppositionQuestionRepository = oppositionQuestionRepository;
        this.deepSeekProperties = deepSeekProperties;
    }

    @Override
    public OppositionQuestionAnalysisResponse analyzeQuestion(String questionId) {
        QuestionDocument question = questionDubboService.findById(questionId);
        OppositionQuestionDocument result = oppositionQuestionRepository.findByQuestionId(questionId)
                .orElseGet(OppositionQuestionDocument::new);
        result.setQuestionId(questionId);
        boolean opposition = isOppositionQuestion(question.getTitle(), question.getContent());
        result.setOpposition(opposition);
        result.setStatus(opposition ? "OPPOSITION" : "NORMAL");
        result.setAiReason(opposition
                ? "The question contains clear yes-or-no, should-or-should-not, or explicit conflicting viewpoints."
                : "The question is primarily knowledge-seeking or explanatory rather than viewpoint-opposed.");
        result.setPositiveKeywords(opposition ? List.of("support", "should", "pros") : List.of());
        result.setNegativeKeywords(opposition ? List.of("oppose", "should not", "cons") : List.of());
        result.setAnalyzedAt(LocalDateTime.now());
        result.setUpdatedAt(LocalDateTime.now());
        OppositionQuestionDocument saved = oppositionQuestionRepository.save(result);
        return toAnalysisResponse(saved);
    }

    @Override
    public OppositionSummaryResponse getSummary(String questionId) {
        QuestionDocument question = questionDubboService.findById(questionId);
        OppositionQuestionDocument oppositionQuestion = oppositionQuestionRepository.findByQuestionId(questionId)
                .orElseGet(() -> {
                    analyzeQuestion(questionId);
                    return oppositionQuestionRepository.findByQuestionId(questionId).orElseGet(OppositionQuestionDocument::new);
                });

        OppositionSummaryResponse summary = new OppositionSummaryResponse();
        summary.setQuestionId(questionId);
        summary.setOpposition(oppositionQuestion.getOpposition());
        summary.setAiReason(oppositionQuestion.getAiReason());

        List<QuestionDocument.AnswerItem> positive = new ArrayList<>();
        List<QuestionDocument.AnswerItem> negative = new ArrayList<>();
        List<QuestionDocument.AnswerItem> neutral = new ArrayList<>();

        for (QuestionDocument.AnswerItem answer : question.getAnswers()) {
            String content = answer.getContent() == null ? "" : answer.getContent().toLowerCase(Locale.ROOT);
            if (content.contains("[正方]") || content.contains("[support]")) {
                positive.add(answer);
            } else if (content.contains("[反方]") || content.contains("[oppose]")) {
                negative.add(answer);
            } else {
                neutral.add(answer);
            }
        }

        summary.setPositiveAnswers(positive);
        summary.setNegativeAnswers(negative);
        summary.setNeutralAnswers(neutral);
        summary.setPositiveSummary(positive.isEmpty() ? "No supporting arguments yet." : "Supporting answers mainly emphasize benefits, necessity, and long-term positive outcomes.");
        summary.setNegativeSummary(negative.isEmpty() ? "No opposing arguments yet." : "Opposing answers mainly emphasize risk, cost, and possible negative outcomes.");
        summary.setSummary(Boolean.TRUE.equals(oppositionQuestion.getOpposition())
                ? "This question has a clear opposition structure and is suitable for support-vs-oppose discussion."
                : "This question is better treated as a normal knowledge Q&A item.");
        return summary;
    }

    private OppositionQuestionAnalysisResponse toAnalysisResponse(OppositionQuestionDocument document) {
        return new OppositionQuestionAnalysisResponse(
                document.getQuestionId(),
                document.getOpposition(),
                document.getStatus(),
                document.getAiReason(),
                document.getPositiveKeywords(),
                document.getNegativeKeywords()
        );
    }

    private boolean isOppositionQuestion(String title, String content) {
        String text = ((title == null ? "" : title) + " " + (content == null ? "" : content)).toLowerCase(Locale.ROOT);
        return text.contains("该不该")
                || text.contains("要不要")
                || text.contains("是否应该")
                || text.contains("该不")
                || text.contains("should")
                || text.contains("whether")
                || text.contains("versus")
                || text.contains("正方")
                || text.contains("反方");
    }
}
