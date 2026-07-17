package com.jellystudy.mongodb.question.service;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import com.jellystudy.mongodb.question.config.NacosConfigProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.StringReader;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

@Service
public class NacosConfigFetchService {

    private final NacosConfigProperties nacosConfigProperties;
    private final String nacosServerAddr;
    private volatile ConfigService configService;

    public NacosConfigFetchService(
            NacosConfigProperties nacosConfigProperties,
            @Value("${NACOS_HOST:127.0.0.1}") String nacosHost,
            @Value("${NACOS_PORT:8848}") String nacosPort
    ) {
        this.nacosConfigProperties = nacosConfigProperties;
        this.nacosServerAddr = nacosHost + ":" + nacosPort;
    }

    public NacosConfigSnapshot fetchQuestionAppConfig() {
        try {
            String rawContent = getConfigService().getConfig(
                    nacosConfigProperties.getDataId(),
                    nacosConfigProperties.getGroup(),
                    nacosConfigProperties.getTimeoutMs()
            );
            Map<String, String> entries = parseProperties(rawContent);
            return new NacosConfigSnapshot(
                    nacosServerAddr,
                    nacosConfigProperties.getDataId(),
                    nacosConfigProperties.getGroup(),
                    rawContent == null ? "" : rawContent,
                    entries,
                    true,
                    null
            );
        } catch (Exception exception) {
            return new NacosConfigSnapshot(
                    nacosServerAddr,
                    nacosConfigProperties.getDataId(),
                    nacosConfigProperties.getGroup(),
                    "",
                    Map.of(),
                    false,
                    exception.getMessage()
            );
        }
    }

    private ConfigService getConfigService() throws Exception {
        if (configService == null) {
            synchronized (this) {
                if (configService == null) {
                    Properties properties = new Properties();
                    properties.setProperty("serverAddr", nacosServerAddr);
                    configService = NacosFactory.createConfigService(properties);
                }
            }
        }
        return configService;
    }

    private Map<String, String> parseProperties(String rawContent) throws IOException {
        if (rawContent == null || rawContent.isBlank()) {
            return Map.of();
        }

        Properties properties = new Properties();
        properties.load(new StringReader(rawContent));

        Map<String, String> entries = new LinkedHashMap<>();
        for (String key : properties.stringPropertyNames()) {
            entries.put(key, properties.getProperty(key));
        }
        return entries;
    }

    public record NacosConfigSnapshot(
            String nacosServerAddr,
            String dataId,
            String group,
            String rawContent,
            Map<String, String> entries,
            boolean configLoaded,
            String errorMessage
    ) {
    }
}
