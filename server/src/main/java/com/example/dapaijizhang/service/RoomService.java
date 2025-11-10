package com.example.dapaijizhang.service;

import com.example.dapaijizhang.dto.CreateRoomRequest;
import com.example.dapaijizhang.dto.JoinRoomRequest;
import com.example.dapaijizhang.dto.ParticipantResponse;
import com.example.dapaijizhang.dto.RoomResponse;
import com.example.dapaijizhang.dto.ScoreRequest;
import com.example.dapaijizhang.model.Participant;
import com.example.dapaijizhang.model.PublicTargetType;
import com.example.dapaijizhang.model.Room;
import com.example.dapaijizhang.model.RoomLog;
import com.example.dapaijizhang.model.ScoreLog;
import com.example.dapaijizhang.repository.ParticipantRepository;
import com.example.dapaijizhang.repository.RoomLogRepository;
import com.example.dapaijizhang.repository.RoomRepository;
import com.example.dapaijizhang.repository.ScoreLogRepository;
import com.example.dapaijizhang.util.RoomCodeGenerator;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final ParticipantRepository participantRepository;
    private final ScoreLogRepository scoreLogRepository;
    private final RoomLogRepository roomLogRepository;
    private final RoomCodeGenerator roomCodeGenerator;

    private static final Set<PublicTargetType> PUBLIC_TARGET_TYPES =
        EnumSet.of(PublicTargetType.TABLE, PublicTargetType.TEA, PublicTargetType.MEAL);

    public RoomService(RoomRepository roomRepository,
                       ParticipantRepository participantRepository,
                       ScoreLogRepository scoreLogRepository,
                       RoomLogRepository roomLogRepository,
                       RoomCodeGenerator roomCodeGenerator) {
        this.roomRepository = roomRepository;
        this.participantRepository = participantRepository;
        this.scoreLogRepository = scoreLogRepository;
        this.roomLogRepository = roomLogRepository;
        this.roomCodeGenerator = roomCodeGenerator;
    }

    @Transactional
    public RoomResponse createRoom(CreateRoomRequest request) {
        Room room = new Room();
        room.setRoomCode(generateUniqueRoomCode());
        room = roomRepository.save(room);

        Participant host = createParticipant(room, request.getHostName());
        addRoomLog(room, String.format("%s 创建了房间", host.getDisplayName()));
        addRoomLog(room, String.format("%s 首次加入房间", host.getDisplayName()));

        createPublicTargets(room);

        roomRepository.flush();
        return loadRoomDetails(room.getRoomCode());
    }

    @Transactional
    public ParticipantResponse joinRoom(String roomCode, JoinRoomRequest request) {
        Room room = getActiveRoom(roomCode);
        String displayName = request.getDisplayName().trim();
        if (!StringUtils.hasText(displayName)) {
            throw new IllegalArgumentException("Display name must not be blank");
        }

        Optional<Participant> existing = participantRepository.findByRoomAndDisplayName(room, displayName);
        Participant participant;
        if (existing.isPresent()) {
            participant = existing.get();
            if (participant.isPublicTarget()) {
                throw new IllegalArgumentException("该名称已被公共计分项使用");
            }
            participant.setActive(true);
            participantRepository.save(participant);
        } else {
            participant = createParticipant(room, displayName);
            addRoomLog(room, String.format("%s 首次加入房间", displayName));
        }
        return new ParticipantResponse(participant);
    }

    @Transactional
    public void leaveRoom(String roomCode, Long participantId) {
        Room room = getActiveRoom(roomCode);
        Participant participant = participantRepository.findById(participantId)
            .filter(p -> p.getRoom().equals(room) && !p.isPublicTarget())
            .orElseThrow(() -> new IllegalArgumentException("参与者不存在"));
        participant.setActive(false);
        participantRepository.save(participant);
        addRoomLog(room, String.format("%s 离开了房间", participant.getDisplayName()));

        boolean hasActivePlayers = !participantRepository
            .findByRoomAndActiveIsTrueAndPublicTargetIsFalse(room)
            .isEmpty();
        if (!hasActivePlayers) {
            closeRoom(room);
        }
    }

    @Transactional
    public RoomResponse recordScore(String roomCode, ScoreRequest request) {
        Room room = getActiveRoom(roomCode);
        Participant giver = participantRepository.findById(request.getGiverId())
            .filter(p -> p.getRoom().equals(room) && p.isActive() && !p.isPublicTarget())
            .orElseThrow(() -> new IllegalArgumentException("计分人不存在或不在房间中"));

        ensureMinimumParticipants(room);

        Participant recipient;
        String recipientName;
        if (request.getRecipientId() != null) {
            recipient = participantRepository.findById(request.getRecipientId())
                .filter(p -> p.getRoom().equals(room) && p.isActive())
                .orElseThrow(() -> new IllegalArgumentException("被计分人不存在"));
            recipientName = recipient.getDisplayName();
        } else if (request.getPublicTargetType() != null) {
            recipient = participantRepository.findByRoomAndPublicTargetType(room, request.getPublicTargetType())
                .orElseThrow(() -> new IllegalArgumentException("公共目标不存在"));
            recipientName = recipient.getDisplayName();
        } else {
            throw new IllegalArgumentException("必须指定被计分人或公共目标");
        }

        int points = request.getPoints();
        recipient.setScore(recipient.getScore() + points);
        participantRepository.save(recipient);

        giver.setScore(giver.getScore() - points);
        participantRepository.save(giver);

        ScoreLog log = new ScoreLog();
        log.setRoom(room);
        log.setGiver(giver);
        log.setRecipientName(recipientName);
        log.setDelta(points);
        log.setDescription(request.getDescription());
        scoreLogRepository.save(log);

        room.setLastScoreAt(OffsetDateTime.now());
        roomRepository.save(room);

        addRoomLog(room, String.format("%s 给 %s 计分 %d 分，自己扣除 %d 分", giver.getDisplayName(), recipientName, points, points));

        roomRepository.flush();
        return loadRoomDetails(room.getRoomCode());
    }

    @Transactional
    public RoomResponse getRoomDetails(String roomCode) {
        return loadRoomDetails(roomCode);
    }

    @Transactional
    public void closeInactiveRooms(OffsetDateTime cutoff) {
        List<Room> toClose = roomRepository.findByActiveIsTrueAndLastScoreAtBefore(cutoff);
        for (Room room : toClose) {
            closeRoom(room);
        }
        List<Room> activeRooms = roomRepository.findByActiveIsTrue();
        for (Room room : activeRooms) {
            boolean hasActivePlayers = !participantRepository
                .findByRoomAndActiveIsTrueAndPublicTargetIsFalse(room)
                .isEmpty();
            if (!hasActivePlayers) {
                closeRoom(room);
            }
        }
    }

    private RoomResponse loadRoomDetails(String roomCode) {
        Room room = roomRepository.findByRoomCode(roomCode)
            .orElseThrow(() -> new IllegalArgumentException("房间不存在"));
        room.getParticipants().size();
        room.getScoreLogs().size();
        room.getRoomLogs().size();
        return new RoomResponse(room);
    }

    private Participant createParticipant(Room room, String displayName) {
        Participant participant = new Participant();
        participant.setRoom(room);
        participant.setDisplayName(displayName);
        participant.setActive(true);
        participant = participantRepository.save(participant);
        room.getParticipants().add(participant);
        return participant;
    }

    private void createPublicTargets(Room room) {
        for (PublicTargetType type : PUBLIC_TARGET_TYPES) {
            Participant participant = new Participant();
            participant.setRoom(room);
            participant.setDisplayName(type.getDisplayName());
            participant.setPublicTarget(true);
            participant.setPublicTargetType(type);
            participant.setActive(true);
            participantRepository.save(participant);
            room.getParticipants().add(participant);
        }
    }

    private Room getActiveRoom(String roomCode) {
        return roomRepository.findByRoomCodeAndActiveIsTrue(roomCode)
            .orElseThrow(() -> new IllegalArgumentException("房间不存在或已关闭"));
    }

    private void ensureMinimumParticipants(Room room) {
        long activeCount = participantRepository.findByRoomAndActiveIsTrueAndPublicTargetIsFalse(room).size();
        if (activeCount < 2) {
            throw new IllegalStateException("房间内人数不足两人，无法计分");
        }
    }

    private void addRoomLog(Room room, String message) {
        RoomLog log = new RoomLog();
        log.setRoom(room);
        log.setMessage(message);
        roomLogRepository.save(log);
        room.getRoomLogs().add(log);
    }

    private void closeRoom(Room room) {
        if (!room.isActive()) {
            return;
        }
        long scoreCount = scoreLogRepository.countByRoom(room);
        if (scoreCount == 0) {
            roomRepository.delete(room);
            return;
        }
        room.setActive(false);
        roomRepository.save(room);
        addRoomLog(room, "房间因长期无计分或空房而关闭");
    }

    private String generateUniqueRoomCode() {
        String code;
        do {
            code = roomCodeGenerator.generate();
        } while (roomRepository.findByRoomCode(code).isPresent());
        return code;
    }
}
