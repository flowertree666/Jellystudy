package com.jellystudy.mongodb.dto;

import java.io.Serial;
import java.io.Serializable;

public class GrowthTaskResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String taskCode;
    private String taskName;
    private String taskType;
    private Integer currentValue;
    private Integer targetValue;
    private Integer rewardPoints;
    private String status;

    public GrowthTaskResponse() {
    }

    public GrowthTaskResponse(
            String taskCode,
            String taskName,
            String taskType,
            Integer currentValue,
            Integer targetValue,
            Integer rewardPoints,
            String status
    ) {
        this.taskCode = taskCode;
        this.taskName = taskName;
        this.taskType = taskType;
        this.currentValue = currentValue;
        this.targetValue = targetValue;
        this.rewardPoints = rewardPoints;
        this.status = status;
    }

    public String getTaskCode() {
        return taskCode;
    }

    public void setTaskCode(String taskCode) {
        this.taskCode = taskCode;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public Integer getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(Integer currentValue) {
        this.currentValue = currentValue;
    }

    public Integer getTargetValue() {
        return targetValue;
    }

    public void setTargetValue(Integer targetValue) {
        this.targetValue = targetValue;
    }

    public Integer getRewardPoints() {
        return rewardPoints;
    }

    public void setRewardPoints(Integer rewardPoints) {
        this.rewardPoints = rewardPoints;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
