package com.example.streaming_platform.service;

import com.example.streaming_platform.config.StorageProperties;
import com.example.streaming_platform.dto.VideoUploadResponse;
import com.example.streaming_platform.entity.Video;
import com.example.streaming_platform.entity.VideoStatus;
import com.example.streaming_platform.exception.BadRequestException;
import com.example.streaming_platform.exception.ResourceNotFoundException;
import com.example.streaming_platform.repository.VideoRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class VideoService {

    private final VideoRepository videoRepository;
    private final StorageProperties storageProperties;
    private final FfmpegService ffmpegService;

    public VideoService(VideoRepository videoRepository,
                        StorageProperties storageProperties,
                        FfmpegService ffmpegService) {
        this.videoRepository = videoRepository;
        this.storageProperties = storageProperties;
        this.ffmpegService = ffmpegService;
    }

    public List<Video> getAllVideos() {
        return videoRepository.findAllByOrderByUploadTimeDesc();
    }

    public Video getVideoById(String videoId) {
        return videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + videoId));
    }

    public VideoUploadResponse uploadVideo(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select a video file to upload.");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            originalFilename = "uploaded-video.mp4";
        }

        String videoId = UUID.randomUUID().toString();
        Path baseDir = Paths.get(storageProperties.baseDir());
        Path videoDir = baseDir.resolve(videoId);

        try {
            Files.createDirectories(videoDir);

            Path savedFilePath = videoDir.resolve(originalFilename);
            Files.copy(file.getInputStream(), savedFilePath);

            Video video = new Video();
            video.setVideoId(videoId);
            video.setOriginalName(originalFilename);
            video.setStatus(VideoStatus.PROCESSING);
            video.setPath(videoDir.toAbsolutePath().toString());
            video.setUploadTime(LocalDateTime.now());

            videoRepository.save(video);

            processVideoAsync(videoId, savedFilePath, videoDir);

            return new VideoUploadResponse(
                    videoId,
                    originalFilename,
                    video.getStatus().name(),
                    "Video uploaded successfully. HLS conversion started."
            );

        } catch (IOException e) {
            throw new BadRequestException("Failed to save uploaded file: " + e.getMessage());
        }
    }

    @Async
    public void processVideoAsync(String videoId, Path inputFile, Path outputDir) {
        Video video = getVideoById(videoId);

        try {
            ffmpegService.convertToHls(inputFile, outputDir);
            video.setStatus(VideoStatus.READY);
            videoRepository.save(video);
        } catch (Exception e) {
            video.setStatus(VideoStatus.FAILED);
            videoRepository.save(video);
        }
    }

    public void deleteVideo(String videoId) {
        Video video = getVideoById(videoId);

        try {
            Path videoDir = Paths.get(video.getPath());
            if (Files.exists(videoDir)) {
                Files.walk(videoDir)
                        .sorted((path1, path2) -> path2.compareTo(path1))
                        .forEach(path -> {
                            try {
                                Files.deleteIfExists(path);
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        });
            }
        } catch (IOException e) {
            throw new BadRequestException("Failed to delete video files: " + e.getMessage());
        }

        videoRepository.delete(video);
    }
}