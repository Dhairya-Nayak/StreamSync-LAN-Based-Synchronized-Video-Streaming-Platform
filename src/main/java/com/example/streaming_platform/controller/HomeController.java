package com.example.streaming_platform.controller;

import com.example.streaming_platform.service.NetworkService;
import com.example.streaming_platform.service.RoomService;
import com.example.streaming_platform.service.VideoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final VideoService videoService;
    private final NetworkService networkService;
    private final RoomService roomService;

    public HomeController(VideoService videoService,
                          NetworkService networkService,
                          RoomService roomService) {
        this.videoService = videoService;
        this.networkService = networkService;
        this.roomService = roomService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("videos", videoService.getAllVideos());
        model.addAttribute("rooms", roomService.getAllRooms());
        model.addAttribute("hostIp", networkService.getHostAddress());
        return "index";
    }
}