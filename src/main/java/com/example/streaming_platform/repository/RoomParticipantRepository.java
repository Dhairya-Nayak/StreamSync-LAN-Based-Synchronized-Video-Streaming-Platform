package com.example.streaming_platform.repository;

import com.example.streaming_platform.entity.RoomParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoomParticipantRepository extends JpaRepository<RoomParticipant, Long> {

    List<RoomParticipant> findByRoom_RoomIdOrderByJoinedAtAsc(String roomId);

    Optional<RoomParticipant> findByRoom_RoomIdAndSessionIdAndRole(String roomId, String sessionId, String role);

    List<RoomParticipant> findAllByRoom_RoomIdAndSessionIdAndRole(String roomId, String sessionId, String role);

    long countByRoom_RoomIdAndRole(String roomId, String role);

    void deleteByRoom_RoomIdAndSessionIdAndRole(String roomId, String sessionId, String role);
}