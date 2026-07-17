package com.jellystudy.mongodb.growth.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jellystudy.mongodb.api.QuestionDubboService;
import com.jellystudy.mongodb.domain.QuestionDocument;
import com.jellystudy.mongodb.dto.GrowthEventMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class GrowthEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(GrowthEventConsumer.class);

    private final GrowthApplicationService growthApplicationService;
    private final QuestionDubboService questionDubboService;
    private final ObjectMapper objectMapper;

    public GrowthEventConsumer(
            GrowthApplicationService growthApplicationService,
            QuestionDubboService questionDubboService,
            ObjectMapper objectMapper
    ) {
        this.growthApplicationService = growthApplicationService;
        this.questionDubboService = questionDubboService;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "${jellystudy.growth.rabbitmq.queue}")
    public void handleEvent(String payload) {
        try {
            GrowthEventMessage event = objectMapper.readValue(payload, GrowthEventMessage.class);
            QuestionDocument question = loadQuestion(event.questionId());
            switch (event.eventType()) {
                case "QUESTION_CREATED" -> growthApplicationService.applyQuestionCreated(
                        event.actorUserId(),
                        event.actorUserName(),
                        event.sourceId(),
                        event.questionId(),
                        question
                );
                case "ANSWER_CREATED" -> growthApplicationService.applyAnswerCreated(
                        event.actorUserId(),
                        event.actorUserName(),
                        event.sourceId(),
                        event.questionId(),
                        question
                );
                case "ANSWER_LIKED" -> growthApplicationService.applyAnswerLiked(
                        event.targetOwnerUserId(),
                        Math.max(1, event.delta()),
                        event.sourceId(),
                        event.questionId(),
                        question
                );
                case "COMMENT_CREATED" -> growthApplicationService.applyCommentCreated(
                        event.actorUserId(),
                        event.actorUserName(),
                        event.sourceId(),
                        event.questionId(),
                        question
                );
                default -> log.info("Ignoring unsupported growth event type {}", event.eventType());
            }
        } catch (Exception exception) {
            log.warn("Failed to consume growth event payload {}", payload, exception);
        }
    }

    private QuestionDocument loadQuestion(String questionId) {
        if (questionId == null || questionId.isBlank()) {
            return null;
        }
        try {
            return questionDubboService.findById(questionId);
        } catch (Exception exception) {
            log.debug("Unable to load question {} for growth enrichment", questionId, exception);
            return null;
        }
    }
}
