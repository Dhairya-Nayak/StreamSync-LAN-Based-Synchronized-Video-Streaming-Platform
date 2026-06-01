package com.example.streaming_platform.dto;

public record ParticipantToastMessage(
        String type,
        String roomId,
        String message
) {
}