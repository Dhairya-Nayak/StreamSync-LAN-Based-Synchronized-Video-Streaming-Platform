package com.example.streaming_platform.service;

import com.example.streaming_platform.entity.Room;
import com.example.streaming_platform.entity.RoomState;
import com.example.streaming_platform.entity.Video;
import com.example.streaming_platform.entity.VideoStatus;
import com.example.streaming_platform.exception.BadRequestException;
import com.example.streaming_platform.exception.ResourceNotFoundException;
import com.example.streaming_platform.repository.RoomRepository;
import com.example.streaming_platform.repository.VideoRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final VideoRepository videoRepository;

    public RoomService(RoomRepository roomRepository, VideoRepository videoRepository) {
        this.roomRepository = roomRepository;
        this.videoRepository = videoRepository;
    }

    public Room createRoom(String videoId, String password, String hostId) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + videoId));

        if (video.getStatus() != VideoStatus.READY) {
            throw new BadRequestException("Video is not ready for streaming");
        }

        return roomRepository.findByVideo_VideoIdAndHostId(videoId, hostId)
                .orElseGet(() -> {
                    Room room = new Room();
                    room.setRoomId(java.util.UUID.randomUUID().toString());
                    room.setVideo(video);
                    room.setHostId(hostId);
                    room.setPassword((password == null || password.isBlank()) ? null : password);
                    room.setPlaybackTime(0.0);
                    room.setState(RoomState.PAUSED);
                    return roomRepository.save(room);
                });
    }
    public Room getRoomById(String roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + roomId));
    }

    public boolean verifyPassword(String roomId, String password) {
        Room room = getRoomById(roomId);

        if (room.getPassword() == null || room.getPassword().isBlank()) {
            return true;
        }

        return room.getPassword().equals(password);
    }

    public void updatePlayback(String roomId, Double playbackTime, RoomState state) {
        Room room = getRoomById(roomId);
        room.setPlaybackTime(playbackTime);
        room.setState(state);
        roomRepository.save(room);
    }

    public void deleteRoom(String roomId) {
        Room room = getRoomById(roomId);
        roomRepository.delete(room);
    }
    public java.util.List<Room> getAllRooms() {
        return roomRepository.findAll();
    }
}