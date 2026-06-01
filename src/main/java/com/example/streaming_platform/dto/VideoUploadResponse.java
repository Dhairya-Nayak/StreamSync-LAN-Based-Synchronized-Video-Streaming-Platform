package com.example.streaming_platform.dto;

public record VideoUploadResponse(
        String videoId,
        String originalName,
        String status,
        String message
) {
}