package com.jellystudy.mongodb.question.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jellystudy.nacos")
public class NacosConfigProperties {

    private String dataId = "jellystudy-question-app.properties";
    private String group = "DEFAULT_GROUP";
    private long timeoutMs = 3000L;

    public String getDataId() {
        return dataId;
    }

    public void setDataId(String dataId) {
        this.dataId = dataId;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public long getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(long timeoutMs) {
        this.timeoutMs = timeoutMs;
    }
}
