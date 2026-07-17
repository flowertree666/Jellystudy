package com.jellystudy.mongodb.question.controller;

import com.jellystudy.mongodb.dto.OppositionQuestionAnalysisResponse;
import com.jellystudy.mongodb.dto.OppositionSummaryResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/opposition")
public class OppositionProxyController {

    private final RestClient restClient;

    public OppositionProxyController(@Value("${opposition.proxy.base-url:http://opposition-app:8080}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    @PostMapping("/questions/{questionId}/analyze")
    public OppositionQuestionAnalysisResponse analyze(@PathVariable String questionId) {
        return restClient.post()
                .uri("/api/opposition/questions/{questionId}/analyze", questionId)
                .retrieve()
                .body(OppositionQuestionAnalysisResponse.class);
    }

    @GetMapping("/questions/{questionId}/summary")
    public OppositionSummaryResponse summary(@PathVariable String questionId) {
        return restClient.get()
                .uri("/api/opposition/questions/{questionId}/summary", questionId)
                .retrieve()
                .body(OppositionSummaryResponse.class);
    }
}
