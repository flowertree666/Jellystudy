package com.jellystudy.mongodb.question.controller;

import com.jellystudy.mongodb.dto.GrowthBadgeResponse;
import com.jellystudy.mongodb.dto.GrowthKnowledgePointRecommendationResponse;
import com.jellystudy.mongodb.dto.GrowthLeaderboardItemResponse;
import com.jellystudy.mongodb.dto.GrowthSummaryResponse;
import com.jellystudy.mongodb.dto.GrowthTaskResponse;
import com.jellystudy.mongodb.domain.QuestionDocument;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.List;

@RestController
@RequestMapping("/api/growth")
public class GrowthProxyController {

    private final RestClient restClient;

    public GrowthProxyController(@Value("${growth.proxy.base-url:http://growth-app:8080}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    @GetMapping("/users/{userId}/summary")
    public GrowthSummaryResponse summary(@PathVariable String userId) {
        return restClient.get()
                .uri("/api/growth/users/{userId}/summary", userId)
                .retrieve()
                .body(GrowthSummaryResponse.class);
    }

    @GetMapping("/users/{userId}/tasks")
    public List<GrowthTaskResponse> tasks(@PathVariable String userId) {
        return restClient.get()
                .uri("/api/growth/users/{userId}/tasks", userId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    @GetMapping("/users/{userId}/badges")
    public List<GrowthBadgeResponse> badges(@PathVariable String userId) {
        return restClient.get()
                .uri("/api/growth/users/{userId}/badges", userId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    @GetMapping("/leaderboard")
    public List<GrowthLeaderboardItemResponse> leaderboard(@RequestParam(defaultValue = "10") int limit) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/growth/leaderboard").queryParam("limit", limit).build())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    @GetMapping("/users/{userId}/knowledge-points/recommendations")
    public List<GrowthKnowledgePointRecommendationResponse> recommendKnowledgePoints(
            @PathVariable String userId,
            @RequestParam(defaultValue = "6") int limit
    ) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/growth/users/{userId}/knowledge-points/recommendations")
                        .queryParam("limit", limit)
                        .build(userId))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    @GetMapping("/users/{userId}/knowledge-points/{knowledgePointId}/related-questions")
    public List<QuestionDocument> relatedQuestions(
            @PathVariable String userId,
            @PathVariable String knowledgePointId,
            @RequestParam(defaultValue = "") String knowledgePointName,
            @RequestParam(defaultValue = "4") int limit
    ) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/growth/users/{userId}/knowledge-points/{knowledgePointId}/related-questions")
                        .queryParam("knowledgePointName", knowledgePointName)
                        .queryParam("limit", limit)
                        .build(userId, knowledgePointId))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    @PostMapping("/users/{userId}/reports/rebuild")
    public GrowthSummaryResponse rebuildReport(@PathVariable String userId) {
        return restClient.post()
                .uri("/api/growth/users/{userId}/reports/rebuild", userId)
                .retrieve()
                .body(GrowthSummaryResponse.class);
    }
}
