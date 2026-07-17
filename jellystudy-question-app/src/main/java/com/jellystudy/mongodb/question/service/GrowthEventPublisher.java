package com.jellystudy.mongodb.question.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jellystudy.mongodb.dto.GrowthEventMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class GrowthEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(GrowthEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final String exchange;

    public GrowthEventPublisher(
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper,
            @Value("${jellystudy.rabbitmq.exchange:jellystudy.events}") String exchange
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
        this.exchange = exchange;
    }

    public void publishQuestionCreated(String questionId, String actorUserId, String actorUserName) {
        publish("qa.question.created", new GrowthEventMessage(
                "QUESTION_CREATED",
                questionId,
                questionId,
                actorUserId,
                actorUserId,
                actorUserName,
                1,
                LocalDateTime.now()
        ));
    }

    public void publishAnswerCreated(String questionId, String answerId, String actorUserId, String actorUserName) {
        publish("qa.answer.created", new GrowthEventMessage(
                "ANSWER_CREATED",
                answerId,
                questionId,
                actorUserId,
                actorUserId,
                actorUserName,
                1,
                LocalDateTime.now()
        ));
    }

    public void publishCommentCreated(String questionId, String commentId, String actorUserId, String actorUserName) {
        publish("qa.comment.created", new GrowthEventMessage(
                "COMMENT_CREATED",
                commentId,
                questionId,
                actorUserId,
                actorUserId,
                actorUserName,
                1,
                LocalDateTime.now()
        ));
    }

    public void publishAnswerLiked(String questionId, String answerId, String targetOwnerUserId, String actorUserId, String actorUserName) {
        publish("qa.answer.liked", new GrowthEventMessage(
                "ANSWER_LIKED",
                answerId,
                questionId,
                targetOwnerUserId,
                actorUserId,
                actorUserName,
                1,
                LocalDateTime.now()
        ));
    }

    private void publish(String routingKey, GrowthEventMessage eventMessage) {
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, objectMapper.writeValueAsString(eventMessage));
        } catch (JsonProcessingException exception) {
            log.warn("Failed to serialize growth event {}", routingKey, exception);
        } catch (Exception exception) {
            log.warn("Failed to publish growth event {}", routingKey, exception);
        }
    }
}
