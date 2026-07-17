package com.jellystudy.mongodb.api;

import com.jellystudy.mongodb.dto.LoadTestSummary;

public interface LoadTestDubboService {

    LoadTestSummary generateQuestions(String token, int count, int batchSize);

    LoadTestSummary deleteGeneratedQuestions(String token);

    LoadTestSummary countGeneratedQuestions(String token);
}
