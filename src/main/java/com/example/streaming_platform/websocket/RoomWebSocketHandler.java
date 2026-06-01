package com.example.streaming_platform.websocket;

import com.example.streaming_platform.dto.ChatMessage;
import com.example.streaming_platform.dto.ParticipantToastMessage;
import com.example.streaming_platform.dto.ParticipantUpdateMessage;
import com.example.streaming_platform.dto.SyncMessage;
import com.example.streaming_platform.entity.Room;
import com.example.streaming_platform.entity.RoomState;
import com.example.streaming_platform.service.RoomParticipantService;
import com.example.streaming_platform.service.RoomService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class RoomWebSocketHandler extends TextWebSocketHandler {

    private final WebSocketSessionRegistry sessionRegistry;
    private final RoomService roomService;
    private final RoomParticipantService participantService;
    private final ObjectMapper objectMapper;

    public RoomWebSocketHandler(WebSocketSessionRegistry sessionRegistry,
                                RoomService roomService,
                                RoomParticipantService participantService) {
        this.sessionRegistry = sessionRegistry;
        this.roomService = roomService;
        this.participantService = participantService;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String roomId = getQueryParam(session, "roomId");
        String role = getQueryParam(session, "role");
        String displayName = getQueryParam(session, "displayName");

        if (roomId != null && !roomId.isBlank()) {
            sessionRegistry.addSession(roomId, session);
            System.out.println("WebSocket connected for room: " + roomId);

            if ("VIEWER".equalsIgnoreCase(role) && displayName != null && !displayName.isBlank()) {
                broadcastToast(roomId, displayName + " joined");
            }

            broadcastParticipantUpdate(roomId);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String roomId = getQueryParam(session, "roomId");
        String role = getQueryParam(session, "role");
        String sessionId = getQueryParam(session, "sessionId");

        if (roomId != null && !roomId.isBlank()) {
            sessionRegistry.removeSession(roomId, session);
            System.out.println("WebSocket disconnected for room: " + roomId);

            if ("VIEWER".equalsIgnoreCase(role) && sessionId != null && !sessionId.isBlank()) {
                List<String> removedNames = participantService.removeViewerParticipants(roomId, sessionId);
                for (String name : removedNames) {
                    broadcastToast(roomId, name + " left");
                }
            }

            if ("HOST".equalsIgnoreCase(role) && sessionId != null && !sessionId.isBlank()) {
                participantService.removeHostParticipant(roomId, sessionId);
                broadcastToast(roomId, "Host left");
            }

            broadcastParticipantUpdate(roomId);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        JsonNode jsonNode = objectMapper.readTree(message.getPayload());
        String type = jsonNode.has("type") ? jsonNode.get("type").asText() : "";

        if ("CHAT".equalsIgnoreCase(type)) {
            ChatMessage chatMessage = objectMapper.treeToValue(jsonNode, ChatMessage.class);
            handleChatMessage(chatMessage);
            return;
        }

        SyncMessage syncMessage = objectMapper.treeToValue(jsonNode, SyncMessage.class);
        String roomId = syncMessage.roomId();

        if (roomId == null || roomId.isBlank()) {
            return;
        }

        if ("PARTICIPANT_REFRESH".equalsIgnoreCase(syncMessage.type())) {
            broadcastParticipantUpdate(roomId);
            return;
        }

        Room room = roomService.getRoomById(roomId);

        String senderSessionId = getQueryParam(session, "sessionId");
        boolean isRealHost = senderSessionId != null && senderSessionId.equals(room.getHostId());

        if (!isRealHost) {
            System.out.println("Blocked non-host WebSocket control attempt for room: " + roomId);
            return;
        }

        RoomState roomState = "PLAYING".equalsIgnoreCase(syncMessage.state())
                ? RoomState.PLAYING
                : RoomState.PAUSED;

        roomService.updatePlayback(roomId, syncMessage.time(), roomState);

        String json = objectMapper.writeValueAsString(syncMessage);

        for (WebSocketSession wsSession : sessionRegistry.getSessions(roomId)) {
            if (wsSession.isOpen()) {
                wsSession.sendMessage(new TextMessage(json));
            }
        }

        broadcastParticipantUpdate(roomId);
    }

    private void handleChatMessage(ChatMessage chatMessage) throws Exception {
        if (chatMessage.roomId() == null || chatMessage.roomId().isBlank()) {
            return;
        }

        if (chatMessage.content() == null || chatMessage.content().isBlank()) {
            return;
        }

        String json = objectMapper.writeValueAsString(chatMessage);

        for (WebSocketSession wsSession : sessionRegistry.getSessions(chatMessage.roomId())) {
            if (wsSession.isOpen()) {
                wsSession.sendMessage(new TextMessage(json));
            }
        }
    }

    private void broadcastParticipantUpdate(String roomId) throws Exception {
        ParticipantUpdateMessage updateMessage = new ParticipantUpdateMessage(
                "PARTICIPANT_UPDATE",
                roomId,
                participantService.getViewerCount(roomId),
                participantService.getTotalParticipantCount(roomId),
                participantService.getParticipantDisplayNames(roomId)
        );

        String json = objectMapper.writeValueAsString(updateMessage);

        for (WebSocketSession wsSession : sessionRegistry.getSessions(roomId)) {
            if (wsSession.isOpen()) {
                wsSession.sendMessage(new TextMessage(json));
            }
        }
    }

    private void broadcastToast(String roomId, String message) throws Exception {
        ParticipantToastMessage toastMessage = new ParticipantToastMessage(
                "PARTICIPANT_TOAST",
                roomId,
                message
        );

        String json = objectMapper.writeValueAsString(toastMessage);

        for (WebSocketSession wsSession : sessionRegistry.getSessions(roomId)) {
            if (wsSession.isOpen()) {
                wsSession.sendMessage(new TextMessage(json));
            }
        }
    }

    private String getQueryParam(WebSocketSession session, String paramName) {
        if (session.getUri() == null || session.getUri().getQuery() == null) {
            return null;
        }

        String[] params = session.getUri().getQuery().split("&");
        for (String param : params) {
            String[] keyValue = param.split("=", 2);
            if (keyValue.length == 2 && keyValue[0].equals(paramName)) {
                return URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8);
            }
        }
        return null;
    }
}