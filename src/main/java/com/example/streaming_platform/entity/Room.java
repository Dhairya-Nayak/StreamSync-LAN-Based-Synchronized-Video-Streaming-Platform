package com.example.streaming_platform.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @Column(name = "room_id", length = 50, nullable = false)
    private String roomId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "video_id", nullable = false)
    private Video video;

    @Column(name = "host_id", length = 100, nullable = false)
    private String hostId;

    @Column(name = "password", length = 100)
    private String password;

    @Column(name = "playback_time", nullable = false)
    private Double playbackTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "state", length = 20, nullable = false)
    private RoomState state;

    public Room() {
    }

    public Room(String roomId, Video video, String hostId, String password, Double playbackTime, RoomState state) {
        this.roomId = roomId;
        this.video = video;
        this.hostId = hostId;
        this.password = password;
        this.playbackTime = playbackTime;
        this.state = state;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public Video getVideo() {
        return video;
    }

    public void setVideo(Video video) {
        this.video = video;
    }

    public String getHostId() {
        return hostId;
    }

    public void setHostId(String hostId) {
        this.hostId = hostId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Double getPlaybackTime() {
        return playbackTime;
    }

    public void setPlaybackTime(Double playbackTime) {
        this.playbackTime = playbackTime;
    }

    public RoomState getState() {
        return state;
    }

    public void setState(RoomState state) {
        this.state = state;
    }
}