package com.jellystudy.mongodb.question.controller;

import com.jellystudy.mongodb.api.EvaluationDubboService;
import com.jellystudy.mongodb.api.QuestionDubboService;
import com.jellystudy.mongodb.domain.EvaluationRecordDocument;
import com.jellystudy.mongodb.domain.QuestionDocument;
import com.jellystudy.mongodb.dto.CreateAnswerRequest;
import com.jellystudy.mongodb.dto.CreateCommentRequest;
import com.jellystudy.mongodb.dto.CreateQuestionRequest;
import com.jellystudy.mongodb.dto.EvaluateAnswerRequest;
import com.jellystudy.mongodb.dto.HotAnswerResponse;
import com.jellystudy.mongodb.dto.QuestionLeaderboardItem;
import com.jellystudy.mongodb.dto.QuestionCountResponse;
import com.jellystudy.mongodb.dto.QuestionViewHistoryItem;
import com.jellystudy.mongodb.dto.SupportRequest;
import com.jellystudy.mongodb.dto.UpdateAnswerRequest;
import com.jellystudy.mongodb.dto.UpdateCommentRequest;
import com.jellystudy.mongodb.dto.UpdateQuestionRequest;
import jakarta.validation.Valid;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private static final String AI_AUTHOR_ID = "u-ai-deepseek";
    private static final String AI_AUTHOR_NAME = "DeepSeek智能助教";

    @DubboReference(check = false)
    private QuestionDubboService questionDubboService;

    @DubboReference(check = false, timeout = 15000, retries = 0)
    private EvaluationDubboService evaluationDubboService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionDocument create(@Valid @RequestBody CreateQuestionRequest request) {
        return questionDubboService.create(request);
    }

    @GetMapping
    public List<QuestionDocument> findAll(@RequestParam(defaultValue = "100") int limit) {
        return questionDubboService.findAll(limit);
    }

    @GetMapping("/{id}")
    public QuestionDocument findById(@PathVariable String id) {
        return questionDubboService.findById(id);
    }

    @GetMapping("/{id}/detail")
    public QuestionDocument getDetail(
            @PathVariable String id,
            @RequestParam(required = false) String viewerUserId
    ) {
        return questionDubboService.getDetail(id, viewerUserId);
    }

    @PutMapping("/{id}")
    public QuestionDocument update(@PathVariable String id, @Valid @RequestBody UpdateQuestionRequest request) {
        return questionDubboService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id, @RequestParam String operatorUserId) {
        questionDubboService.delete(id, operatorUserId);
    }

    @PostMapping("/{id}/answers")
    public QuestionDocument addAnswer(@PathVariable String id, @Valid @RequestBody CreateAnswerRequest request) {
        return questionDubboService.addAnswer(id, request);
    }

    @PostMapping("/{id}/ai-answer")
    public QuestionDocument addAiAnswer(@PathVariable String id) {
        String content = evaluationDubboService.generateAnswer(id);
        CreateAnswerRequest request = new CreateAnswerRequest(
                AI_AUTHOR_ID,
                AI_AUTHOR_NAME,
                null,
                content
        );
        return questionDubboService.addAnswer(id, request);
    }

    @PutMapping("/{questionId}/answers/{answerId}")
    public QuestionDocument updateAnswer(
            @PathVariable String questionId,
            @PathVariable String answerId,
            @Valid @RequestBody UpdateAnswerRequest request
    ) {
        return questionDubboService.updateAnswer(questionId, answerId, request);
    }

    @DeleteMapping("/{questionId}/answers/{answerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAnswer(
            @PathVariable String questionId,
            @PathVariable String answerId,
            @RequestParam String operatorUserId
    ) {
        questionDubboService.deleteAnswer(questionId, answerId, operatorUserId);
    }

    @PostMapping("/{id}/comments")
    public QuestionDocument addComment(@PathVariable String id, @Valid @RequestBody CreateCommentRequest request) {
        return questionDubboService.addComment(id, request);
    }

    @PutMapping("/{questionId}/comments/{commentId}")
    public QuestionDocument updateComment(
            @PathVariable String questionId,
            @PathVariable String commentId,
            @Valid @RequestBody UpdateCommentRequest request
    ) {
        return questionDubboService.updateComment(questionId, commentId, request);
    }

    @DeleteMapping("/{questionId}/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(
            @PathVariable String questionId,
            @PathVariable String commentId,
            @RequestParam String operatorUserId
    ) {
        questionDubboService.deleteComment(questionId, commentId, operatorUserId);
    }

    @PostMapping("/{id}/supports")
    public QuestionDocument support(@PathVariable String id, @Valid @RequestBody SupportRequest request) {
        return questionDubboService.support(id, request);
    }

    @DeleteMapping("/{id}/supports")
    public QuestionDocument cancelSupport(@PathVariable String id, @Valid @RequestBody SupportRequest request) {
        return questionDubboService.cancelSupport(id, request);
    }

    @GetMapping("/statistics/count")
    public QuestionCountResponse countQuestions() {
        return questionDubboService.countQuestions();
    }

    @GetMapping("/statistics/hottest")
    public QuestionDocument hottestQuestion() {
        return questionDubboService.findHottestQuestion();
    }

    @GetMapping("/statistics/popular")
    public List<QuestionLeaderboardItem> popularQuestions(@RequestParam(defaultValue = "10") int limit) {
        return questionDubboService.findPopularQuestions(limit);
    }

    @GetMapping("/statistics/most-viewed")
    public List<QuestionDocument> mostViewedQuestions(@RequestParam(defaultValue = "10") int limit) {
        return questionDubboService.findMostViewedQuestions(limit);
    }

    @GetMapping("/history/recent")
    public List<QuestionViewHistoryItem> recentViewHistory(
            @RequestParam String viewerUserId,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return questionDubboService.findRecentViewHistory(viewerUserId, limit);
    }

    @GetMapping("/statistics/top-answers")
    public List<HotAnswerResponse> highSupportAnswers(@RequestParam(defaultValue = "10") int limit) {
        return questionDubboService.findHighSupportAnswers(limit);
    }

    @GetMapping("/recommendations")
    public List<QuestionDocument> recommendations() {
        return questionDubboService.findRecommendations();
    }

    @GetMapping("/knowledge-points/search")
    public List<QuestionDocument> byKnowledgePointKeyword(@RequestParam String keyword) {
        return questionDubboService.findByKnowledgePointKeyword(keyword);
    }

    @GetMapping("/knowledge-points/{knowledgePointId}")
    public List<QuestionDocument> byKnowledgePoint(@PathVariable String knowledgePointId) {
        return questionDubboService.findByKnowledgePoint(knowledgePointId);
    }

    @PostMapping("/{id}/evaluations/question")
    public QuestionDocument evaluateQuestion(@PathVariable String id) {
        return evaluationDubboService.evaluateQuestion(id);
    }

    @PostMapping("/{questionId}/answers/{answerId}/evaluations")
    public QuestionDocument evaluateAnswer(
            @PathVariable String questionId,
            @PathVariable String answerId,
            @Valid @RequestBody EvaluateAnswerRequest request
    ) {
        return evaluationDubboService.evaluateAnswer(questionId, answerId, request);
    }

    @GetMapping("/{id}/evaluations/question/records")
    public List<EvaluationRecordDocument> questionEvaluationRecords(
            @PathVariable String id,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return evaluationDubboService.listQuestionRecords(id, limit);
    }

    @GetMapping("/{questionId}/answers/{answerId}/evaluations/records")
    public List<EvaluationRecordDocument> answerEvaluationRecords(
            @PathVariable String questionId,
            @PathVariable String answerId,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return evaluationDubboService.listAnswerRecords(questionId, answerId, limit);
    }
}
