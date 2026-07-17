package com.jellystudy.mongodb.opposition.controller;

import com.jellystudy.mongodb.api.OppositionChallengeDubboService;
import com.jellystudy.mongodb.dto.OppositionQuestionAnalysisResponse;
import com.jellystudy.mongodb.dto.OppositionSummaryResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/opposition")
public class OppositionController {

    private final OppositionChallengeDubboService oppositionChallengeDubboService;

    public OppositionController(OppositionChallengeDubboService oppositionChallengeDubboService) {
        this.oppositionChallengeDubboService = oppositionChallengeDubboService;
    }

    @PostMapping("/questions/{questionId}/analyze")
    public OppositionQuestionAnalysisResponse analyze(@PathVariable String questionId) {
        return oppositionChallengeDubboService.analyzeQuestion(questionId);
    }

    @GetMapping("/questions/{questionId}/summary")
    public OppositionSummaryResponse summary(@PathVariable String questionId) {
        return oppositionChallengeDubboService.getSummary(questionId);
    }
}
