package com.example.streaming_platform.service;

import com.example.streaming_platform.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class FfmpegService {

    @Value("${app.ffmpeg.command}")
    private String ffmpegCommand;

    public void convertToHls(Path inputFile, Path outputDir) {
        try {
            Files.createDirectories(outputDir);

            Path playlistPath = outputDir.resolve("index.m3u8");
            Path segmentPattern = outputDir.resolve("segment_%03d.ts");

            List<String> command = new ArrayList<>();
            command.add(ffmpegCommand);
            command.add("-i");
            command.add(inputFile.toAbsolutePath().toString());
            command.add("-codec:v");
            command.add("libx264");
            command.add("-codec:a");
            command.add("aac");
            command.add("-start_number");
            command.add("0");
            command.add("-hls_time");
            command.add("2");
            command.add("-hls_list_size");
            command.add("0");
            command.add("-f");
            command.add("hls");
            command.add("-hls_segment_filename");
            command.add(segmentPattern.toAbsolutePath().toString());
            command.add(playlistPath.toAbsolutePath().toString());

            ProcessBuilder processBuilder = new ProcessBuilder(command);
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append(System.lineSeparator());
                }
            }

            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new BadRequestException("FFmpeg conversion failed:\n" + output);
            }

            if (!Files.exists(playlistPath)) {
                throw new BadRequestException("HLS playlist file was not generated.");
            }

        } catch (IOException e) {
            throw new BadRequestException("FFmpeg IO error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BadRequestException("FFmpeg process interrupted.");
        }
    }
}