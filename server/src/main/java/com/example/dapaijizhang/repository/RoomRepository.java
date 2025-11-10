package com.example.dapaijizhang.repository;

import com.example.dapaijizhang.model.Room;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {

    Optional<Room> findByRoomCodeAndActiveIsTrue(String roomCode);

    Optional<Room> findByRoomCode(String roomCode);

    List<Room> findByActiveIsTrueAndLastScoreAtBefore(OffsetDateTime cutoff);

    List<Room> findByActiveIsTrue();
}
