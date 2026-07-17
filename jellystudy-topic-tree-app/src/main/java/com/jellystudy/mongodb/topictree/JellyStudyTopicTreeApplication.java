package com.jellystudy.mongodb.topictree;

import com.jellystudy.mongodb.topictree.config.DeepSeekProperties;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableDubbo
@EnableConfigurationProperties(DeepSeekProperties.class)
@SpringBootApplication
public class JellyStudyTopicTreeApplication {

    public static void main(String[] args) {
        SpringApplication.run(JellyStudyTopicTreeApplication.class, args);
    }
}
