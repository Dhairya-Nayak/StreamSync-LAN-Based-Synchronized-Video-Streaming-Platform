package com.example.streaming_platform.dto;

import java.util.List;

public record ParticipantUpdateMessage(
        String type,
        String roomId,
        Long viewerCount,
        Long totalCount,
        List<String> participants
) {
}