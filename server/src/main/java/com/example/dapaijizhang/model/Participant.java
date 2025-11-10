package com.example.dapaijizhang.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "participants")
public class Participant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "room_id")
    private Room room;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(name = "score", nullable = false)
    private int score = 0;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "public_target", nullable = false)
    private boolean publicTarget = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "public_target_type")
    private PublicTargetType publicTargetType;

    @Column(name = "joined_at", nullable = false)
    private OffsetDateTime joinedAt = OffsetDateTime.now();

    public Long getId() {
        return id;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isPublicTarget() {
        return publicTarget;
    }

    public void setPublicTarget(boolean publicTarget) {
        this.publicTarget = publicTarget;
    }

    public PublicTargetType getPublicTargetType() {
        return publicTargetType;
    }

    public void setPublicTargetType(PublicTargetType publicTargetType) {
        this.publicTargetType = publicTargetType;
    }

    public OffsetDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(OffsetDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
