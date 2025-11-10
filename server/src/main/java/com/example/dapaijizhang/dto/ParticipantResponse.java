package com.example.dapaijizhang.dto;

import com.example.dapaijizhang.model.Participant;
import com.example.dapaijizhang.model.PublicTargetType;
import java.time.OffsetDateTime;

public class ParticipantResponse {

    private final Long id;
    private final String displayName;
    private final int score;
    private final boolean active;
    private final boolean publicTarget;
    private final PublicTargetType publicTargetType;
    private final OffsetDateTime joinedAt;

    public ParticipantResponse(Participant participant) {
        this.id = participant.getId();
        this.displayName = participant.getDisplayName();
        this.score = participant.getScore();
        this.active = participant.isActive();
        this.publicTarget = participant.isPublicTarget();
        this.publicTargetType = participant.getPublicTargetType();
        this.joinedAt = participant.getJoinedAt();
    }

    public Long getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getScore() {
        return score;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isPublicTarget() {
        return publicTarget;
    }

    public PublicTargetType getPublicTargetType() {
        return publicTargetType;
    }

    public OffsetDateTime getJoinedAt() {
        return joinedAt;
    }
}
