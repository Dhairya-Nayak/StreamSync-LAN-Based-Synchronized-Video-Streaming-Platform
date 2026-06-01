package com.example.streaming_platform.repository;

import com.example.streaming_platform.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, String> {

    Optional<Room> findByVideo_VideoIdAndHostId(String videoId, String hostId);
}