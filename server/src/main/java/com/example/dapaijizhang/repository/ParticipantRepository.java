package com.example.dapaijizhang.repository;

import com.example.dapaijizhang.model.Participant;
import com.example.dapaijizhang.model.PublicTargetType;
import com.example.dapaijizhang.model.Room;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipantRepository extends JpaRepository<Participant, Long> {

    List<Participant> findByRoomAndActiveIsTrueAndPublicTargetIsFalse(Room room);

    List<Participant> findByRoomAndPublicTargetIsTrue(Room room);

    Optional<Participant> findByRoomAndDisplayName(Room room, String displayName);

    Optional<Participant> findByRoomAndPublicTargetType(Room room, PublicTargetType type);
}
