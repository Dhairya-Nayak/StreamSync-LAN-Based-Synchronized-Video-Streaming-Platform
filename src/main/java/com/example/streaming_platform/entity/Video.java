package com.example.streaming_platform.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "videos")
public class Video {

    @Id
    @Column(name = "video_id", length = 50, nullable = false)
    private String videoId;

    @Column(name = "original_name", length = 255, nullable = false)
    private String originalName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private VideoStatus status;

    @Column(name = "path", length = 500, nullable = false)
    private String path;

    @Column(name = "upload_time", nullable = false)
    private LocalDateTime uploadTime;

    public Video() {
    }

    public Video(String videoId, String originalName, VideoStatus status, String path, LocalDateTime uploadTime) {
        this.videoId = videoId;
        this.originalName = originalName;
        this.status = status;
        this.path = path;
        this.uploadTime = uploadTime;
    }

    public String getVideoId() {
        return videoId;
    }

    public void setVideoId(String videoId) {
        this.videoId = videoId;
    }

    public String getOriginalName() {
        return originalName;
    }

    public void setOriginalName(String originalName) {
        this.originalName = originalName;
    }

    public VideoStatus getStatus() {
        return status;
    }

    public void setStatus(VideoStatus status) {
        this.status = status;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public LocalDateTime getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(LocalDateTime uploadTime) {
        this.uploadTime = uploadTime;
    }
}