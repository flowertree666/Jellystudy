package com.jellystudy.mongodb.evaluation.config;

import com.jellystudy.mongodb.domain.QuestionStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

import java.util.List;
import java.util.Locale;

@Configuration
public class MongoConfig {

    @Bean
    public MongoCustomConversions mongoCustomConversions() {
        return new MongoCustomConversions(List.of(new QuestionStatusReadConverter()));
    }

    @ReadingConverter
    static class QuestionStatusReadConverter implements Converter<String, QuestionStatus> {

        @Override
        public QuestionStatus convert(String source) {
            if (source == null || source.isBlank()) {
                return QuestionStatus.OPEN;
            }
            return QuestionStatus.valueOf(source.trim().toUpperCase(Locale.ROOT));
        }
    }
}
