package com.jellystudy.mongodb.question;

import com.jellystudy.mongodb.question.config.NacosConfigProperties;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableDubbo
@EnableConfigurationProperties(NacosConfigProperties.class)
@SpringBootApplication
public class JellyStudyQuestionApplication {

    public static void main(String[] args) {
        SpringApplication.run(JellyStudyQuestionApplication.class, args);
    }
}
