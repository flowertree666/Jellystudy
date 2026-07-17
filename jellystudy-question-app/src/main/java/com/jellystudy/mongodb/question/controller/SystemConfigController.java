package com.jellystudy.mongodb.question.controller;

import com.jellystudy.mongodb.question.service.NacosConfigFetchService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
public class SystemConfigController {

    private static final String NOTICE_CONFIG_KEY = "jellystudy.system.notice";

    private final NacosConfigFetchService nacosConfigFetchService;

    @Value("${jellystudy.runtime.instance-name:question-app}")
    private String instanceName;

    @Value("${server.port}")
    private String serverPort;

    @Value("${dubbo.protocol.port}")
    private String dubboPort;

    public SystemConfigController(NacosConfigFetchService nacosConfigFetchService) {
        this.nacosConfigFetchService = nacosConfigFetchService;
    }

    @GetMapping("/runtime")
    public RuntimeConfigResponse runtimeConfig() {
        NacosConfigFetchService.NacosConfigSnapshot snapshot = nacosConfigFetchService.fetchQuestionAppConfig();
        return new RuntimeConfigResponse(
                instanceName,
                serverPort,
                dubboPort,
                snapshot.nacosServerAddr(),
                snapshot.dataId(),
                snapshot.group(),
                snapshot.entries().get("jellystudy.system.notice"),
                snapshot.configLoaded(),
                snapshot.errorMessage(),
                snapshot.rawContent()
        );
    }

    @GetMapping("/nacos-config")
    public NacosNoticeConfigResponse nacosConfig() {
        NacosConfigFetchService.NacosConfigSnapshot snapshot = nacosConfigFetchService.fetchQuestionAppConfig();
        return new NacosNoticeConfigResponse(
                NOTICE_CONFIG_KEY,
                snapshot.entries().get(NOTICE_CONFIG_KEY),
                snapshot.configLoaded(),
                snapshot.errorMessage(),
                snapshot.dataId(),
                snapshot.group()
        );
    }

    public record RuntimeConfigResponse(
            String instanceName,
            String serverPort,
            String dubboPort,
            String nacosServerAddr,
            String dataId,
            String group,
            String noticeMessage,
            boolean configLoaded,
            String errorMessage,
            String rawConfig
    ) {
    }

    public record NacosNoticeConfigResponse(
            String configKey,
            String configValue,
            boolean configLoaded,
            String errorMessage,
            String dataId,
            String group
    ) {
    }
}
