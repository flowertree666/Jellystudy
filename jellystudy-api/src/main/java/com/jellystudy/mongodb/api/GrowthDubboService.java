package com.jellystudy.mongodb.api;

import com.jellystudy.mongodb.dto.GrowthBadgeResponse;
import com.jellystudy.mongodb.dto.GrowthKnowledgePointRecommendationResponse;
import com.jellystudy.mongodb.dto.GrowthLeaderboardItemResponse;
import com.jellystudy.mongodb.dto.GrowthSummaryResponse;
import com.jellystudy.mongodb.dto.GrowthTaskResponse;

import java.util.List;

public interface GrowthDubboService {

    GrowthSummaryResponse getGrowthSummary(String userId);

    List<GrowthTaskResponse> listTasks(String userId);

    List<GrowthBadgeResponse> listBadges(String userId);

    List<GrowthLeaderboardItemResponse> getLeaderboard(int limit);

    GrowthSummaryResponse rebuildAiReport(String userId);

    List<GrowthKnowledgePointRecommendationResponse> recommendKnowledgePoints(String userId, int limit);
}
