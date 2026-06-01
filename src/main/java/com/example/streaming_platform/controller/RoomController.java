package com.example.streaming_platform.controller;

import com.example.streaming_platform.entity.Room;
import com.example.streaming_platform.service.NetworkService;
import com.example.streaming_platform.service.RoomParticipantService;
import com.example.streaming_platform.service.RoomService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class RoomController {

    private final RoomService roomService;
    private final NetworkService networkService;
    private final RoomParticipantService participantService;

    public RoomController(RoomService roomService,
                          NetworkService networkService,
                          RoomParticipantService participantService) {
        this.roomService = roomService;
        this.networkService = networkService;
        this.participantService = participantService;
    }

    @PostMapping("/rooms/create")
    public String createRoom(@RequestParam("videoId") String videoId,
                             @RequestParam(value = "password", required = false) String password,
                             HttpSession session) {
        String hostId = session.getId();
        Room room = roomService.createRoom(videoId, password, hostId);
        return "redirect:/host/room/" + room.getRoomId();
    }

    @GetMapping("/host/room/{roomId}")
    public String hostRoom(@PathVariable String roomId, HttpSession session, Model model) {
        Room room = roomService.getRoomById(roomId);

        if (!room.getHostId().equals(session.getId())) {
            return "redirect:/join/" + roomId;
        }

        participantService.registerHostIfAbsent(roomId, session.getId());

        model.addAttribute("room", room);
        model.addAttribute("role", "HOST");
        model.addAttribute("hostIp", networkService.getHostAddress());
        model.addAttribute("shareLink", "http://" + networkService.getHostAddress() + ":8082/join/" + roomId);
        model.addAttribute("sessionId", session.getId());
        model.addAttribute("participants", participantService.getParticipants(roomId));
        model.addAttribute("viewerCount", participantService.getViewerCount(roomId));
        model.addAttribute("displayName", "Host");
        return "room";
    }

    @GetMapping("/join/{roomId}")
    public String joinRoomPage(@PathVariable String roomId, HttpSession session, Model model) {
        Room room = roomService.getRoomById(roomId);
        boolean requiresPassword = room.getPassword() != null && !room.getPassword().isBlank();

        model.addAttribute("room", room);
        model.addAttribute("requiresPassword", requiresPassword);
        model.addAttribute("sessionId", session.getId());
        return "join";
    }

    @PostMapping("/join/{roomId}")
    public String joinRoom(@PathVariable String roomId,
                           @RequestParam(value = "password", required = false) String password,
                           @RequestParam("displayName") String displayName,
                           HttpSession session,
                           Model model) {
        Room room = roomService.getRoomById(roomId);

        if (!roomService.verifyPassword(roomId, password)) {
            model.addAttribute("room", room);
            model.addAttribute("requiresPassword", true);
            model.addAttribute("error", "Invalid password");
            model.addAttribute("sessionId", session.getId());
            return "join";
        }

        participantService.registerViewer(roomId, session.getId(), displayName);

        model.addAttribute("room", room);
        model.addAttribute("role", "VIEWER");
        model.addAttribute("hostIp", networkService.getHostAddress());
        model.addAttribute("shareLink", "http://" + networkService.getHostAddress() + ":8082/join/" + roomId);
        model.addAttribute("sessionId", session.getId());
        model.addAttribute("participants", participantService.getParticipants(roomId));
        model.addAttribute("viewerCount", participantService.getViewerCount(roomId));
        model.addAttribute("displayName", displayName);
        return "room";
    }

    @PostMapping("/rooms/{roomId}/delete")
    public String deleteRoom(@PathVariable String roomId, HttpSession session) {
        Room room = roomService.getRoomById(roomId);
        if (!room.getHostId().equals(session.getId())) {
            return "redirect:/join/" + roomId;
        }
        roomService.deleteRoom(roomId);
        return "redirect:/";
    }
}