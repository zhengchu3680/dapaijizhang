package com.example.dapaijizhang.controller;

import com.example.dapaijizhang.dto.CreateRoomRequest;
import com.example.dapaijizhang.dto.JoinRoomRequest;
import com.example.dapaijizhang.dto.ParticipantResponse;
import com.example.dapaijizhang.dto.RoomResponse;
import com.example.dapaijizhang.dto.ScoreRequest;
import com.example.dapaijizhang.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse createRoom(@Valid @RequestBody CreateRoomRequest request) {
        return roomService.createRoom(request);
    }

    @GetMapping("/{roomCode}")
    public RoomResponse getRoom(@PathVariable String roomCode) {
        return roomService.getRoomDetails(roomCode);
    }

    @PostMapping("/{roomCode}/participants")
    @ResponseStatus(HttpStatus.CREATED)
    public ParticipantResponse joinRoom(@PathVariable String roomCode,
                                        @Valid @RequestBody JoinRoomRequest request) {
        return roomService.joinRoom(roomCode, request);
    }

    @PostMapping("/{roomCode}/participants/{participantId}/leave")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leaveRoom(@PathVariable String roomCode, @PathVariable Long participantId) {
        roomService.leaveRoom(roomCode, participantId);
    }

    @PostMapping("/{roomCode}/scores")
    public RoomResponse recordScore(@PathVariable String roomCode,
                                    @Valid @RequestBody ScoreRequest request) {
        return roomService.recordScore(roomCode, request);
    }
}
