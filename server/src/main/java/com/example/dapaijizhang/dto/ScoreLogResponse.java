package com.example.dapaijizhang.dto;

import com.example.dapaijizhang.model.ScoreLog;
import java.time.OffsetDateTime;

public class ScoreLogResponse {

    private final Long id;
    private final String giverName;
    private final String recipientName;
    private final int delta;
    private final String description;
    private final OffsetDateTime createdAt;

    public ScoreLogResponse(ScoreLog log) {
        this.id = log.getId();
        this.giverName = log.getGiver() != null ? log.getGiver().getDisplayName() : null;
        this.recipientName = log.getRecipientName();
        this.delta = log.getDelta();
        this.description = log.getDescription();
        this.createdAt = log.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public String getGiverName() {
        return giverName;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public int getDelta() {
        return delta;
    }

    public String getDescription() {
        return description;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
