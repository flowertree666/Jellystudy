package com.jellystudy.mongodb.dto;

import java.io.Serial;
import java.io.Serializable;

public class GrowthLeaderboardItemResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private int rank;
    private String userId;
    private String userName;
    private int totalPoints;
    private int level;
    private String title;
    private int answerCreatedCount;
    private int likedAnswerCount;

    public GrowthLeaderboardItemResponse() {
    }

    public GrowthLeaderboardItemResponse(
            int rank,
            String userId,
            String userName,
            int totalPoints,
            int level,
            String title,
            int answerCreatedCount,
            int likedAnswerCount
    ) {
        this.rank = rank;
        this.userId = userId;
        this.userName = userName;
        this.totalPoints = totalPoints;
        this.level = level;
        this.title = title;
        this.answerCreatedCount = answerCreatedCount;
        this.likedAnswerCount = likedAnswerCount;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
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

    public int getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(int totalPoints) {
        this.totalPoints = totalPoints;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getAnswerCreatedCount() {
        return answerCreatedCount;
    }

    public void setAnswerCreatedCount(int answerCreatedCount) {
        this.answerCreatedCount = answerCreatedCount;
    }

    public int getLikedAnswerCount() {
        return likedAnswerCount;
    }

    public void setLikedAnswerCount(int likedAnswerCount) {
        this.likedAnswerCount = likedAnswerCount;
    }
}
