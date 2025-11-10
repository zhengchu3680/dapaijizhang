package com.example.dapaijizhang.dto;

import com.example.dapaijizhang.model.RoomLog;
import java.time.OffsetDateTime;

public class RoomLogResponse {

    private final Long id;
    private final String message;
    private final OffsetDateTime createdAt;

    public RoomLogResponse(RoomLog roomLog) {
        this.id = roomLog.getId();
        this.message = roomLog.getMessage();
        this.createdAt = roomLog.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
