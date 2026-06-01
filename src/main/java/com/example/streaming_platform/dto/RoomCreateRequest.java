package com.example.streaming_platform.dto;

public record RoomCreateRequest(
        String videoId,
        String password
) {
}