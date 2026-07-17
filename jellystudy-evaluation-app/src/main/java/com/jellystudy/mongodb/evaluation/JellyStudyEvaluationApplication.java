package com.jellystudy.mongodb.evaluation;

import com.jellystudy.mongodb.evaluation.config.DeepSeekProperties;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableDubbo
@SpringBootApplication
@EnableConfigurationProperties(DeepSeekProperties.class)
public class JellyStudyEvaluationApplication {

    public static void main(String[] args) {
        SpringApplication.run(JellyStudyEvaluationApplication.class, args);
    }
}
