package com.example.dapaijizhang.service;

import java.time.OffsetDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RoomCleanupTask {

    private static final Logger LOGGER = LoggerFactory.getLogger(RoomCleanupTask.class);
    private final RoomService roomService;

    public RoomCleanupTask(RoomService roomService) {
        this.roomService = roomService;
    }

    @Scheduled(fixedDelayString = "PT1H")
    public void cleanup() {
        OffsetDateTime cutoff = OffsetDateTime.now().minusHours(24);
        LOGGER.debug("Running room cleanup with cutoff {}", cutoff);
        roomService.closeInactiveRooms(cutoff);
    }
}
