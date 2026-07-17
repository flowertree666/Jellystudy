package com.jellystudy.mongodb.growth;

import com.jellystudy.mongodb.growth.config.DeepSeekProperties;
import com.jellystudy.mongodb.growth.config.GrowthProperties;
import com.jellystudy.mongodb.growth.config.NacosConfigProperties;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableDubbo
@EnableConfigurationProperties({
        GrowthProperties.class,
        NacosConfigProperties.class,
        DeepSeekProperties.class
})
@SpringBootApplication
public class JellyStudyGrowthApplication {

    public static void main(String[] args) {
        SpringApplication.run(JellyStudyGrowthApplication.class, args);
    }
}
