package com.example.streaming_platform.controller;

import com.example.streaming_platform.entity.Video;
import com.example.streaming_platform.service.VideoService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
@RequestMapping("/stream")
public class StreamController {

    private final VideoService videoService;

    public StreamController(VideoService videoService) {
        this.videoService = videoService;
    }

    @GetMapping("/{videoId}/{filename:.+}")
    @ResponseBody
    public ResponseEntity<Resource> streamFile(@PathVariable String videoId,
                                               @PathVariable String filename) {
        Video video = videoService.getVideoById(videoId);
        Path filePath = Paths.get(video.getPath()).resolve(filename);
        Resource resource = new FileSystemResource(filePath);

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        MediaType mediaType;
        if (filename.endsWith(".m3u8")) {
            mediaType = MediaType.parseMediaType("application/vnd.apple.mpegurl");
        } else if (filename.endsWith(".ts")) {
            mediaType = MediaType.parseMediaType("video/mp2t");
        } else {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(resource);
    }
}