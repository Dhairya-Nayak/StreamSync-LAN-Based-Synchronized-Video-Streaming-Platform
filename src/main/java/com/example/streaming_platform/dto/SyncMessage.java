package com.example.streaming_platform.dto;

public record SyncMessage(
        String type,
        String roomId,
        Double time,
        String state,
        String senderRole
) {
}