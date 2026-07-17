package com.jellystudy.mongodb.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Document(collection = "growth_accounts")
public class GrowthAccountDocument implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private String id;
    @Indexed(unique = true)
    private String userId;
    private String userName;
    private Integer totalPoints = 0;
    private Integer level = 1;
    private String title;
    private Integer weeklyPoints = 0;
    private Integer monthlyPoints = 0;
    private Integer acceptedAnswerCount = 0;
    private Integer likedAnswerCount = 0;
    private Integer commentCount = 0;
    private Integer questionCreatedCount = 0;
    private Integer answerCreatedCount = 0;
    private Integer activeDays = 0;
    private LocalDateTime updatedAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Integer getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getWeeklyPoints() {
        return weeklyPoints;
    }

    public void setWeeklyPoints(Integer weeklyPoints) {
        this.weeklyPoints = weeklyPoints;
    }

    public Integer getMonthlyPoints() {
        return monthlyPoints;
    }

    public void setMonthlyPoints(Integer monthlyPoints) {
        this.monthlyPoints = monthlyPoints;
    }

    public Integer getAcceptedAnswerCount() {
        return acceptedAnswerCount;
    }

    public void setAcceptedAnswerCount(Integer acceptedAnswerCount) {
        this.acceptedAnswerCount = acceptedAnswerCount;
    }

    public Integer getLikedAnswerCount() {
        return likedAnswerCount;
    }

    public void setLikedAnswerCount(Integer likedAnswerCount) {
        this.likedAnswerCount = likedAnswerCount;
    }

    public Integer getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Integer commentCount) {
        this.commentCount = commentCount;
    }

    public Integer getQuestionCreatedCount() {
        return questionCreatedCount;
    }

    public void setQuestionCreatedCount(Integer questionCreatedCount) {
        this.questionCreatedCount = questionCreatedCount;
    }

    public Integer getAnswerCreatedCount() {
        return answerCreatedCount;
    }

    public void setAnswerCreatedCount(Integer answerCreatedCount) {
        this.answerCreatedCount = answerCreatedCount;
    }

    public Integer getActiveDays() {
        return activeDays;
    }

    public void setActiveDays(Integer activeDays) {
        this.activeDays = activeDays;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
