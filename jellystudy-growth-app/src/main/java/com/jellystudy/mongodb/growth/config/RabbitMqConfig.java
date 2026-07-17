package com.jellystudy.mongodb.growth.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Bean
    public TopicExchange growthEventsExchange(GrowthProperties growthProperties) {
        return new TopicExchange(growthProperties.getRabbitmq().getExchange(), true, false);
    }

    @Bean
    public Queue growthEventsQueue(GrowthProperties growthProperties) {
        return new Queue(growthProperties.getRabbitmq().getQueue(), true);
    }

    @Bean
    public Binding growthEventsBinding(
            Queue growthEventsQueue,
            TopicExchange growthEventsExchange,
            GrowthProperties growthProperties
    ) {
        return BindingBuilder.bind(growthEventsQueue)
                .to(growthEventsExchange)
                .with(growthProperties.getRabbitmq().getRoutingKeyPattern());
    }
}
