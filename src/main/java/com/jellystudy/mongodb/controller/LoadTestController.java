package com.jellystudy.mongodb.controller;

import com.jellystudy.mongodb.dto.LoadTestSummary;
import com.jellystudy.mongodb.service.LoadTestDataService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/load-test")
public class LoadTestController {

    private final LoadTestDataService loadTestDataService;

    public LoadTestController(LoadTestDataService loadTestDataService) {
        this.loadTestDataService = loadTestDataService;
    }

    @PostMapping("/questions")
    public LoadTestSummary generateQuestions(
            @RequestParam(defaultValue = "1000000") int count,
            @RequestParam(defaultValue = "5000") int batchSize,
            @RequestParam String token
    ) {
        return loadTestDataService.generateQuestions(token, count, batchSize);
    }

    @DeleteMapping("/questions")
    public LoadTestSummary deleteGeneratedQuestions(@RequestParam String token) {
        return loadTestDataService.deleteGeneratedQuestions(token);
    }

    @GetMapping("/questions/count")
    public LoadTestSummary countGeneratedQuestions(@RequestParam String token) {
        return loadTestDataService.countGeneratedQuestions(token);
    }
}
