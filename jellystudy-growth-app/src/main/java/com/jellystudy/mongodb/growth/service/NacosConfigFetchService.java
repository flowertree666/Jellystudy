package com.jellystudy.mongodb.growth.service;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import com.jellystudy.mongodb.growth.config.NacosConfigProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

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

    public NacosConfigSnapshot fetchGrowthConfig() {
        try {
            String rawContent = getConfigService().getConfig(
                    nacosConfigProperties.getDataId(),
                    nacosConfigProperties.getGroup(),
                    nacosConfigProperties.getTimeoutMs()
            );
            Properties properties = new Properties();
            if (rawContent != null && !rawContent.isBlank()) {
                properties.load(new StringReader(rawContent));
            }
            Map<String, String> entries = new LinkedHashMap<>();
            for (String key : properties.stringPropertyNames()) {
                entries.put(key, properties.getProperty(key));
            }
            return new NacosConfigSnapshot(
                    nacosServerAddr,
                    nacosConfigProperties.getDataId(),
                    nacosConfigProperties.getGroup(),
                    entries,
                    rawContent == null ? "" : rawContent
            );
        } catch (Exception exception) {
            return new NacosConfigSnapshot(
                    nacosServerAddr,
                    nacosConfigProperties.getDataId(),
                    nacosConfigProperties.getGroup(),
                    Map.of(),
                    ""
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

    public record NacosConfigSnapshot(
            String nacosServerAddr,
            String dataId,
            String group,
            Map<String, String> entries,
            String rawConfig
    ) {
    }
}
