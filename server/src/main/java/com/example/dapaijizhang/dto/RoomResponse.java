package com.example.dapaijizhang.dto;

import com.example.dapaijizhang.model.Room;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class RoomResponse {

    private final String roomCode;
    private final boolean active;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime lastScoreAt;
    private final List<ParticipantResponse> participants;
    private final List<ScoreLogResponse> scoreLogs;
    private final List<RoomLogResponse> roomLogs;

    public RoomResponse(Room room) {
        this.roomCode = room.getRoomCode();
        this.active = room.isActive();
        this.createdAt = room.getCreatedAt();
        this.lastScoreAt = room.getLastScoreAt();
        this.participants = room.getParticipants().stream()
            .map(ParticipantResponse::new)
            .collect(Collectors.toList());
        this.scoreLogs = room.getScoreLogs().stream()
            .map(ScoreLogResponse::new)
            .collect(Collectors.toList());
        this.roomLogs = room.getRoomLogs().stream()
            .map(RoomLogResponse::new)
            .collect(Collectors.toList());
    }

    public String getRoomCode() {
        return roomCode;
    }

    public boolean isActive() {
        return active;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getLastScoreAt() {
        return lastScoreAt;
    }

    public List<ParticipantResponse> getParticipants() {
        return participants;
    }

    public List<ScoreLogResponse> getScoreLogs() {
        return scoreLogs;
    }

    public List<RoomLogResponse> getRoomLogs() {
        return roomLogs;
    }
}
