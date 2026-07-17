package com.jellystudy.mongodb.growth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jellystudy.growth")
public class GrowthProperties {

    private int leaderboardCacheTtlSeconds = 300;
    private int summaryCacheTtlSeconds = 300;
    private final Points points = new Points();
    private final RabbitMq rabbitmq = new RabbitMq();

    public int getLeaderboardCacheTtlSeconds() {
        return leaderboardCacheTtlSeconds;
    }

    public void setLeaderboardCacheTtlSeconds(int leaderboardCacheTtlSeconds) {
        this.leaderboardCacheTtlSeconds = leaderboardCacheTtlSeconds;
    }

    public int getSummaryCacheTtlSeconds() {
        return summaryCacheTtlSeconds;
    }

    public void setSummaryCacheTtlSeconds(int summaryCacheTtlSeconds) {
        this.summaryCacheTtlSeconds = summaryCacheTtlSeconds;
    }

    public Points getPoints() {
        return points;
    }

    public RabbitMq getRabbitmq() {
        return rabbitmq;
    }

    public static class Points {

        private int answerCreated = 5;
        private int answerLiked = 2;
        private int commentCreated = 1;
        private int questionCreated = 3;

        public int getAnswerCreated() {
            return answerCreated;
        }

        public void setAnswerCreated(int answerCreated) {
            this.answerCreated = answerCreated;
        }

        public int getAnswerLiked() {
            return answerLiked;
        }

        public void setAnswerLiked(int answerLiked) {
            this.answerLiked = answerLiked;
        }

        public int getCommentCreated() {
            return commentCreated;
        }

        public void setCommentCreated(int commentCreated) {
            this.commentCreated = commentCreated;
        }

        public int getQuestionCreated() {
            return questionCreated;
        }

        public void setQuestionCreated(int questionCreated) {
            this.questionCreated = questionCreated;
        }
    }

    public static class RabbitMq {

        private String exchange = "jellystudy.events";
        private String queue = "growth.events.queue";
        private String routingKeyPattern = "qa.#";

        public String getExchange() {
            return exchange;
        }

        public void setExchange(String exchange) {
            this.exchange = exchange;
        }

        public String getQueue() {
            return queue;
        }

        public void setQueue(String queue) {
            this.queue = queue;
        }

        public String getRoutingKeyPattern() {
            return routingKeyPattern;
        }

        public void setRoutingKeyPattern(String routingKeyPattern) {
            this.routingKeyPattern = routingKeyPattern;
        }
    }
}
