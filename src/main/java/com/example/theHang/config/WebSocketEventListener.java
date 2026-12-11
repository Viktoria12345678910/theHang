package com.example.theHang.config;

import com.example.theHang.controller.HangoutSocketController;
import com.example.theHang.service.RoomService;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
public class WebSocketEventListener {

    private final RoomService roomService;
    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketEventListener(RoomService roomService, SimpMessagingTemplate messagingTemplate) {
        this.roomService = roomService;
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Long sessionId = Long.valueOf(accessor.getSessionId());
        if (sessionId == null) return;

        roomService.removePlayer(sessionId).ifPresent(player -> {
            if (player.getCurrentRoomId() != null) {
                messagingTemplate.convertAndSend(
                        "/topic/room/" + player.getCurrentRoomId(),
                        new HangoutSocketController.RoomEvent(
                                "LEAVE",
                                Long.valueOf(sessionId),
                                player.getNickname(),
                                player.getCurrentRoomId(),
                                null,
                                player.getX(),
                                player.getY(),
                                player.getZ(),
                                player.getRotation(),
                                null
                        )
                );
            }
        });
    }
}
