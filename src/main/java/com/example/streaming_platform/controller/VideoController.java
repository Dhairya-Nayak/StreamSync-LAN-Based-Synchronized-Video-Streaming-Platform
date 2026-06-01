package com.example.streaming_platform.controller;

import com.example.streaming_platform.dto.VideoUploadResponse;
import com.example.streaming_platform.entity.Video;
import com.example.streaming_platform.service.VideoService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Controller
@RequestMapping("/videos")
public class VideoController {

    private final VideoService videoService;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
    }

    @PostMapping("/upload")
    @ResponseBody
    public ResponseEntity<VideoUploadResponse> uploadVideo(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(videoService.uploadVideo(file));
    }

    @GetMapping("/all")
    @ResponseBody
    public ResponseEntity<List<Video>> getAllVideos() {
        return ResponseEntity.ok(videoService.getAllVideos());
    }

    @PostMapping("/{videoId}/delete")
    public String deleteVideo(@PathVariable String videoId) {
        videoService.deleteVideo(videoId);
        return "redirect:/";
    }
}