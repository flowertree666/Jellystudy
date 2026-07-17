package com.jellystudy.mongodb.growth.controller;

import com.jellystudy.mongodb.growth.service.NacosConfigFetchService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/growth/system")
public class GrowthSystemController {

    private final NacosConfigFetchService nacosConfigFetchService;

    @Value("${jellystudy.runtime.instance-name:growth-app}")
    private String instanceName;

    public GrowthSystemController(NacosConfigFetchService nacosConfigFetchService) {
        this.nacosConfigFetchService = nacosConfigFetchService;
    }

    @GetMapping("/runtime")
    public GrowthRuntimeResponse runtime() {
        NacosConfigFetchService.NacosConfigSnapshot snapshot = nacosConfigFetchService.fetchGrowthConfig();
        return new GrowthRuntimeResponse(
                instanceName,
                snapshot.nacosServerAddr(),
                snapshot.dataId(),
                snapshot.group(),
                snapshot.entries().get("growth.points.answer-create"),
                snapshot.rawConfig()
        );
    }

    public record GrowthRuntimeResponse(
            String instanceName,
            String nacosServerAddr,
            String dataId,
            String group,
            String answerCreatedPoints,
            String rawConfig
    ) {
    }
}
