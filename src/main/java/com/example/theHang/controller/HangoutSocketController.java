package com.example.theHang.controller;

import com.example.theHang.model.Player;
import com.example.theHang.service.RoomService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.messaging.simp.SimpMessageType;

import java.util.Map;
import java.util.List;
import com.example.theHang.dto.PlayerSnapshot;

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
            @DestinationVariable Long roomId,
            @Payload JoinRequest request,
            SimpMessageHeaderAccessor headerAccessor
    ) {
        Long sessionId = Long.valueOf(headerAccessor.getSessionId());
        if (sessionId == null) return;

        Player player = new Player(sessionId, request.homeRoomId(), roomId, request.nickname(), request.avatarConfig(), 0, 0, 0, 0);
        roomService.addPlayer(player);

        messagingTemplate.convertAndSend(
                "/topic/room/" + roomId,
                new RoomEvent("JOIN", sessionId, request.nickname(), roomId, null, 0, 0, 0, 0, request.avatarConfig())
        );
    }

    @MessageMapping("/room/{roomId}/move")
    public void handleMove(
            @DestinationVariable Long roomId,
            @Payload MoveRequest request,
            SimpMessageHeaderAccessor headerAccessor
    ) {
        Long sessionId = Long.valueOf(headerAccessor.getSessionId());
        if (sessionId == null) return;

        roomService.getPlayer(sessionId).ifPresent(player -> {
            if (roomId.equals(player.getCurrentRoomId())) {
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
        Long sessionId = Long.valueOf(headerAccessor.getSessionId());
        Long targetRoomId = request.targetRoomId();
        if (sessionId == null || targetRoomId == null || targetRoomId <= 0) return;

        roomService.getPlayer(sessionId).ifPresent(player -> {
            Long previousRoomId = roomService.switchRoom(sessionId, targetRoomId).orElse(null);

            if (previousRoomId != null && !previousRoomId.equals(targetRoomId)) {
                messagingTemplate.convertAndSend(
                        "/topic/room/" + previousRoomId,
                        new RoomEvent("LEAVE", sessionId, player.getNickname(), previousRoomId, targetRoomId,
                                player.getX(), player.getY(), player.getZ(), player.getRotation(), null)
                );
            }

            messagingTemplate.convertAndSend(
                    "/topic/room/" + targetRoomId,
                    new RoomEvent("JOIN", sessionId, player.getNickname(), targetRoomId, previousRoomId,
                            player.getX(), player.getY(), player.getZ(), player.getRotation(), player.getAvatarConfig())
            );
        });
      }

    private void sendRoomSnapshot(Long sessionId, Long roomId) {
      List<PlayerSnapshot> occupants = roomService.getPlayersInRoom(roomId).stream()
            .filter(p -> !sessionId.equals(p.getSessionId()))
            .map(p -> new PlayerSnapshot(
                    p.getSessionId(),
                    p.getNickname(),
                    p.getX(),
                    p.getY(),
                    p.getZ(),
                    p.getRotation(),
                    p.getAvatarConfig()
            ))
            .toList();

      SimpMessageHeaderAccessor headers = SimpMessageHeaderAccessor.create(SimpMessageType.MESSAGE);
      headers.setSessionId(String.valueOf(sessionId));
      headers.setLeaveMutable(true);

      messagingTemplate.convertAndSendToUser(
            String.valueOf(sessionId),
            "/queue/room-snapshot",
            new RoomSnapshotEvent("SNAPSHOT", roomId, occupants),
            headers.getMessageHeaders()
      );
    }

    public record JoinRequest(String nickname, Map<String, Object> avatarConfig, Long homeRoomId) {}
    public record MoveRequest(int x, int y, int z, int rotation) {}
    public record SwitchRoomRequest(Long targetRoomId) {}
    public record RoomEvent(
            String type,
            Long sessionId,
            String nickname,
            Long roomId,
            Long otherRoomId,
            int x,
            int y,
            int z,
            int rotation,
            Map<String, Object> avatarConfig
    ) {}
    public record RoomSnapshotEvent(
        String type,
        Long roomId,
        List<PlayerSnapshot> players
    ) {}
}
