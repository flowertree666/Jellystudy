package com.jellystudy.mongodb.opposition;

import com.jellystudy.mongodb.opposition.config.DeepSeekProperties;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableDubbo
@EnableConfigurationProperties(DeepSeekProperties.class)
@SpringBootApplication
public class JellyStudyOppositionApplication {

    public static void main(String[] args) {
        SpringApplication.run(JellyStudyOppositionApplication.class, args);
    }
}
