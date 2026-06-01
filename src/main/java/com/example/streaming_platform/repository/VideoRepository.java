package com.example.streaming_platform.repository;

import com.example.streaming_platform.entity.Video;
import com.example.streaming_platform.entity.VideoStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VideoRepository extends JpaRepository<Video, String> {

    List<Video> findAllByOrderByUploadTimeDesc();

    List<Video> findByStatusOrderByUploadTimeDesc(VideoStatus status);
}