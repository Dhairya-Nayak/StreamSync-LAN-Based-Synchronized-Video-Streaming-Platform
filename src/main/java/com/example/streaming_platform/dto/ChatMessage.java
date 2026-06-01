package com.example.streaming_platform.dto;

public record ChatMessage(
        String type,
        String roomId,
        String senderName,
        String senderRole,
        String content
) {
}