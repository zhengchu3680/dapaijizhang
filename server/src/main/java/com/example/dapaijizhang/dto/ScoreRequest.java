package com.example.dapaijizhang.dto;

import com.example.dapaijizhang.model.PublicTargetType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ScoreRequest {

    @NotNull
    private Long giverId;

    private Long recipientId;

    private PublicTargetType publicTargetType;

    @Min(1)
    private int points;

    private String description;

    public Long getGiverId() {
        return giverId;
    }

    public void setGiverId(Long giverId) {
        this.giverId = giverId;
    }

    public Long getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(Long recipientId) {
        this.recipientId = recipientId;
    }

    public PublicTargetType getPublicTargetType() {
        return publicTargetType;
    }

    public void setPublicTargetType(PublicTargetType publicTargetType) {
        this.publicTargetType = publicTargetType;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
