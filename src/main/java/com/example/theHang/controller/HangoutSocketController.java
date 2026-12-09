package com.example.theHang.controller;

import com.example.theHang.model.Player;
import com.example.theHang.service.RoomService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class HangoutSocketController {

    private final RoomService roomService;
    private final SimpMessagingTemplate messagingTemplate;

    public HangoutSocketController(RoomService roomService, SimpMessagingTemplate messagingTemplate) {
        this.roomService = roomService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/room/{roomId}/join")
    public void handleJoin(
            @DestinationVariable String roomId,
            @Payload JoinRequest request,
            SimpMessageHeaderAccessor headerAccessor
    ) {
        String sessionId = headerAccessor.getSessionId();
        if (sessionId == null) return;

        Player player = new Player(sessionId, request.nickname(), roomId, request.avatarConfig());
        roomService.addPlayer(player);

        messagingTemplate.convertAndSend(
                "/topic/room/" + roomId,
                new RoomEvent("JOIN", sessionId, request.nickname(), roomId, null, 0, 0, 0, 0, request.avatarConfig())
        );
    }

    @MessageMapping("/room/{roomId}/move")
    public void handleMove(
            @DestinationVariable String roomId,
            @Payload MoveRequest request,
            SimpMessageHeaderAccessor headerAccessor
    ) {
        String sessionId = headerAccessor.getSessionId();
        if (sessionId == null) return;

        roomService.getPlayer(sessionId).ifPresent(player -> {
            if (roomId.equals(player.getRoomId())) {
                roomService.updatePosition(sessionId, roomId, request.x(), request.y(), request.z(), request.rotation());
                messagingTemplate.convertAndSend(
                        "/topic/room/" + roomId,
                        new RoomEvent("MOVE", sessionId, player.getNickname(), roomId, null,
                                request.x(), request.y(), request.z(), request.rotation(), null)
                );
            }
        });
    }

    @MessageMapping("/room/switch")
    public void handleSwitchRoom(
            @Payload SwitchRoomRequest request,
            SimpMessageHeaderAccessor headerAccessor
    ) {
        String sessionId = headerAccessor.getSessionId();
        String targetRoom = request.targetRoom();
        if (sessionId == null || targetRoom == null || targetRoom.isBlank()) return;

        roomService.getPlayer(sessionId).ifPresent(player -> {
            String previousRoom = roomService.switchRoom(sessionId, targetRoom).orElse(null);

            if (previousRoom != null && !previousRoom.equals(targetRoom)) {
                messagingTemplate.convertAndSend(
                        "/topic/room/" + previousRoom,
                        new RoomEvent("LEAVE", sessionId, player.getNickname(), previousRoom, targetRoom,
                                player.getX(), player.getY(), player.getZ(), player.getRotation(), null)
                );
            }

            messagingTemplate.convertAndSend(
                    "/topic/room/" + targetRoom,
                    new RoomEvent("JOIN", sessionId, player.getNickname(), targetRoom, previousRoom,
                            player.getX(), player.getY(), player.getZ(), player.getRotation(), player.getAvatarConfig())
            );
        });
    }

    public record JoinRequest(String nickname, Map<String, Object> avatarConfig) {}
    public record MoveRequest(double x, double y, double z, double rotation) {}
    public record SwitchRoomRequest(String targetRoom) {}
    public record RoomEvent(
            String type,
            String sessionId,
            String nickname,
            String roomId,
            String otherRoomId,
            double x,
            double y,
            double z,
            double rotation,
            Map<String, Object> avatarConfig
    ) {}
}
