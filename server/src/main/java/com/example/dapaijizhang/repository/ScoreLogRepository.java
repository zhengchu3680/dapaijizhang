package com.example.dapaijizhang.repository;

import com.example.dapaijizhang.model.Room;
import com.example.dapaijizhang.model.ScoreLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScoreLogRepository extends JpaRepository<ScoreLog, Long> {

    List<ScoreLog> findByRoomOrderByCreatedAtAsc(Room room);

    long countByRoom(Room room);
}
