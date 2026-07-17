package com.jellystudy.mongodb.controller;

import com.jellystudy.mongodb.domain.QuestionDocument;
import com.jellystudy.mongodb.dto.CreateAnswerRequest;
import com.jellystudy.mongodb.dto.CreateCommentRequest;
import com.jellystudy.mongodb.dto.CreateQuestionRequest;
import com.jellystudy.mongodb.dto.HotAnswerResponse;
import com.jellystudy.mongodb.dto.QuestionCountResponse;
import com.jellystudy.mongodb.dto.SupportRequest;
import com.jellystudy.mongodb.dto.UpdateAnswerRequest;
import com.jellystudy.mongodb.dto.UpdateCommentRequest;
import com.jellystudy.mongodb.dto.UpdateQuestionRequest;
import com.jellystudy.mongodb.service.QuestionService;
import jakarta.validation.Valid;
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

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionDocument create(@Valid @RequestBody CreateQuestionRequest request) {
        return questionService.create(request);
    }

    @GetMapping
    public List<QuestionDocument> findAll(@RequestParam(defaultValue = "100") int limit) {
        return questionService.findAll(limit);
    }

    @GetMapping("/{id}")
    public QuestionDocument findById(@PathVariable String id) {
        return questionService.findById(id);
    }

    @GetMapping("/{id}/detail")
    public QuestionDocument getDetail(@PathVariable String id) {
        return questionService.getDetail(id);
    }

    @PutMapping("/{id}")
    public QuestionDocument update(@PathVariable String id, @Valid @RequestBody UpdateQuestionRequest request) {
        return questionService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id, @RequestParam String operatorUserId) {
        questionService.delete(id, operatorUserId);
    }

    @PostMapping("/{id}/answers")
    public QuestionDocument addAnswer(@PathVariable String id, @Valid @RequestBody CreateAnswerRequest request) {
        return questionService.addAnswer(id, request);
    }

    @PutMapping("/{questionId}/answers/{answerId}")
    public QuestionDocument updateAnswer(
            @PathVariable String questionId,
            @PathVariable String answerId,
            @Valid @RequestBody UpdateAnswerRequest request
    ) {
        return questionService.updateAnswer(questionId, answerId, request);
    }

    @DeleteMapping("/{questionId}/answers/{answerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAnswer(
            @PathVariable String questionId,
            @PathVariable String answerId,
            @RequestParam String operatorUserId
    ) {
        questionService.deleteAnswer(questionId, answerId, operatorUserId);
    }

    @PostMapping("/{id}/comments")
    public QuestionDocument addComment(@PathVariable String id, @Valid @RequestBody CreateCommentRequest request) {
        return questionService.addComment(id, request);
    }

    @PutMapping("/{questionId}/comments/{commentId}")
    public QuestionDocument updateComment(
            @PathVariable String questionId,
            @PathVariable String commentId,
            @Valid @RequestBody UpdateCommentRequest request
    ) {
        return questionService.updateComment(questionId, commentId, request);
    }

    @DeleteMapping("/{questionId}/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(
            @PathVariable String questionId,
            @PathVariable String commentId,
            @RequestParam String operatorUserId
    ) {
        questionService.deleteComment(questionId, commentId, operatorUserId);
    }

    @PostMapping("/{id}/supports")
    public QuestionDocument support(@PathVariable String id, @Valid @RequestBody SupportRequest request) {
        return questionService.support(id, request);
    }

    @DeleteMapping("/{id}/supports")
    public QuestionDocument cancelSupport(@PathVariable String id, @Valid @RequestBody SupportRequest request) {
        return questionService.cancelSupport(id, request);
    }

    @GetMapping("/statistics/count")
    public QuestionCountResponse countQuestions() {
        return questionService.countQuestions();
    }

    @GetMapping("/statistics/hottest")
    public QuestionDocument hottestQuestion() {
        return questionService.findHottestQuestion();
    }

    @GetMapping("/statistics/top-answers")
    public List<HotAnswerResponse> highSupportAnswers(@RequestParam(defaultValue = "10") int limit) {
        return questionService.findHighSupportAnswers(limit);
    }

    @GetMapping("/recommendations")
    public List<QuestionDocument> recommendations() {
        return questionService.findRecommendations();
    }

    @GetMapping("/knowledge-points/search")
    public List<QuestionDocument> byKnowledgePointKeyword(@RequestParam String keyword) {
        return questionService.findByKnowledgePointKeyword(keyword);
    }

    @GetMapping("/knowledge-points/{knowledgePointId}")
    public List<QuestionDocument> byKnowledgePoint(@PathVariable String knowledgePointId) {
        return questionService.findByKnowledgePoint(knowledgePointId);
    }
}
