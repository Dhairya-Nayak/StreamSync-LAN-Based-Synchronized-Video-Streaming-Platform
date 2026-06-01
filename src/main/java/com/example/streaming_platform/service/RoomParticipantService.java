package com.example.streaming_platform.service;

import com.example.streaming_platform.entity.Room;
import com.example.streaming_platform.entity.RoomParticipant;
import com.example.streaming_platform.exception.BadRequestException;
import com.example.streaming_platform.repository.RoomParticipantRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoomParticipantService {

    private final RoomParticipantRepository participantRepository;
    private final RoomService roomService;

    public RoomParticipantService(RoomParticipantRepository participantRepository,
                                  RoomService roomService) {
        this.participantRepository = participantRepository;
        this.roomService = roomService;
    }

    public void registerHostIfAbsent(String roomId, String sessionId) {
        Room room = roomService.getRoomById(roomId);

        participantRepository.findByRoom_RoomIdAndSessionIdAndRole(roomId, sessionId, "HOST")
                .orElseGet(() -> {
                    RoomParticipant participant = new RoomParticipant();
                    participant.setRoom(room);
                    participant.setSessionId(sessionId);
                    participant.setDisplayName("Host");
                    participant.setRole("HOST");
                    participant.setJoinedAt(LocalDateTime.now());
                    return participantRepository.save(participant);
                });
    }

    public void registerViewer(String roomId, String sessionId, String displayName) {
        if (displayName == null || displayName.isBlank()) {
            throw new BadRequestException("Name is required");
        }

        Room room = roomService.getRoomById(roomId);

        RoomParticipant participant = new RoomParticipant();
        participant.setRoom(room);
        participant.setSessionId(sessionId);
        participant.setDisplayName(displayName.trim());
        participant.setRole("VIEWER");
        participant.setJoinedAt(LocalDateTime.now());

        participantRepository.save(participant);
    }

    public List<RoomParticipant> getParticipants(String roomId) {
        return participantRepository.findByRoom_RoomIdOrderByJoinedAtAsc(roomId);
    }

    public long getViewerCount(String roomId) {
        return participantRepository.countByRoom_RoomIdAndRole(roomId, "VIEWER");
    }

    public long getTotalParticipantCount(String roomId) {
        return getParticipants(roomId).size();
    }

    public List<String> getParticipantDisplayNames(String roomId) {
        return getParticipants(roomId)
                .stream()
                .map(participant -> participant.getDisplayName() + " (" + participant.getRole() + ")")
                .collect(Collectors.toList());
    }

    public void removeHostParticipant(String roomId, String sessionId) {
        participantRepository.deleteByRoom_RoomIdAndSessionIdAndRole(roomId, sessionId, "HOST");
    }

    public List<String> removeViewerParticipants(String roomId, String sessionId) {
        List<RoomParticipant> viewers =
                participantRepository.findAllByRoom_RoomIdAndSessionIdAndRole(roomId, sessionId, "VIEWER");

        List<String> removedNames = viewers.stream()
                .map(RoomParticipant::getDisplayName)
                .collect(Collectors.toList());

        participantRepository.deleteAll(viewers);
        return removedNames;
    }
}