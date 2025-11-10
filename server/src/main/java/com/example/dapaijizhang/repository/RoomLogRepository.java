package com.example.dapaijizhang.repository;

import com.example.dapaijizhang.model.Room;
import com.example.dapaijizhang.model.RoomLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomLogRepository extends JpaRepository<RoomLog, Long> {

    List<RoomLog> findByRoomOrderByCreatedAtAsc(Room room);
}
