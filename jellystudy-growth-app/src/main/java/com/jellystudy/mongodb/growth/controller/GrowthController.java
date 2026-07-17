package com.jellystudy.mongodb.growth.controller;

import com.jellystudy.mongodb.dto.GrowthBadgeResponse;
import com.jellystudy.mongodb.dto.GrowthKnowledgePointRecommendationResponse;
import com.jellystudy.mongodb.dto.GrowthLeaderboardItemResponse;
import com.jellystudy.mongodb.dto.GrowthSummaryResponse;
import com.jellystudy.mongodb.dto.GrowthTaskResponse;
import com.jellystudy.mongodb.domain.QuestionDocument;
import com.jellystudy.mongodb.growth.service.GrowthApplicationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/growth")
public class GrowthController {

    private final GrowthApplicationService growthApplicationService;

    public GrowthController(GrowthApplicationService growthApplicationService) {
        this.growthApplicationService = growthApplicationService;
    }

    @GetMapping("/users/{userId}/summary")
    public GrowthSummaryResponse summary(@PathVariable String userId) {
        return growthApplicationService.getGrowthSummary(userId);
    }

    @GetMapping("/users/{userId}/tasks")
    public List<GrowthTaskResponse> tasks(@PathVariable String userId) {
        return growthApplicationService.listTasks(userId);
    }

    @GetMapping("/users/{userId}/badges")
    public List<GrowthBadgeResponse> badges(@PathVariable String userId) {
        return growthApplicationService.listBadges(userId);
    }

    @GetMapping("/leaderboard")
    public List<GrowthLeaderboardItemResponse> leaderboard(@RequestParam(defaultValue = "10") int limit) {
        return growthApplicationService.getLeaderboard(limit);
    }

    @GetMapping("/users/{userId}/knowledge-points/recommendations")
    public List<GrowthKnowledgePointRecommendationResponse> recommendKnowledgePoints(
            @PathVariable String userId,
            @RequestParam(defaultValue = "6") int limit
    ) {
        return growthApplicationService.recommendKnowledgePoints(userId, limit);
    }

    @GetMapping("/users/{userId}/knowledge-points/{knowledgePointId}/related-questions")
    public List<QuestionDocument> relatedQuestions(
            @PathVariable String userId,
            @PathVariable String knowledgePointId,
            @RequestParam(defaultValue = "") String knowledgePointName,
            @RequestParam(defaultValue = "4") int limit
    ) {
        return growthApplicationService.recommendRelatedQuestions(userId, knowledgePointId, knowledgePointName, limit);
    }

    @PostMapping("/users/{userId}/reports/rebuild")
    public GrowthSummaryResponse rebuildReport(@PathVariable String userId) {
        return growthApplicationService.rebuildAiReport(userId);
    }
}
