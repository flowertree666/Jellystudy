package com.jellystudy.mongodb.dto;

import java.io.Serial;
import java.io.Serializable;

public class GrowthBadgeResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String badgeCode;
    private String badgeName;
    private String badgeDescription;
    private boolean unlocked;
    private int progress;
    private int target;

    public GrowthBadgeResponse() {
    }

    public GrowthBadgeResponse(
            String badgeCode,
            String badgeName,
            String badgeDescription,
            boolean unlocked,
            int progress,
            int target
    ) {
        this.badgeCode = badgeCode;
        this.badgeName = badgeName;
        this.badgeDescription = badgeDescription;
        this.unlocked = unlocked;
        this.progress = progress;
        this.target = target;
    }

    public String getBadgeCode() {
        return badgeCode;
    }

    public void setBadgeCode(String badgeCode) {
        this.badgeCode = badgeCode;
    }

    public String getBadgeName() {
        return badgeName;
    }

    public void setBadgeName(String badgeName) {
        this.badgeName = badgeName;
    }

    public String getBadgeDescription() {
        return badgeDescription;
    }

    public void setBadgeDescription(String badgeDescription) {
        this.badgeDescription = badgeDescription;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public int getTarget() {
        return target;
    }

    public void setTarget(int target) {
        this.target = target;
    }
}
