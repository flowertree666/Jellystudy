package com.jellystudy.mongodb.api;

import com.jellystudy.mongodb.dto.OppositionQuestionAnalysisResponse;
import com.jellystudy.mongodb.dto.OppositionSummaryResponse;

public interface OppositionChallengeDubboService {

    OppositionQuestionAnalysisResponse analyzeQuestion(String questionId);

    OppositionSummaryResponse getSummary(String questionId);
}
