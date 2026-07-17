package com.jellystudy.mongodb.question.controller;

import com.jellystudy.mongodb.api.LoadTestDubboService;
import com.jellystudy.mongodb.dto.LoadTestSummary;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/load-test")
public class LoadTestController {

    @DubboReference(check = false)
    private LoadTestDubboService loadTestDubboService;

    @PostMapping("/questions")
    public LoadTestSummary generateQuestions(
            @RequestParam(defaultValue = "1000000") int count,
            @RequestParam(defaultValue = "5000") int batchSize,
            @RequestParam String token
    ) {
        return loadTestDubboService.generateQuestions(token, count, batchSize);
    }

    @DeleteMapping("/questions")
    public LoadTestSummary deleteGeneratedQuestions(@RequestParam String token) {
        return loadTestDubboService.deleteGeneratedQuestions(token);
    }

    @GetMapping("/questions/count")
    public LoadTestSummary countGeneratedQuestions(@RequestParam String token) {
        return loadTestDubboService.countGeneratedQuestions(token);
    }
}
