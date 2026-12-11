package com.example.theHang.dto;

import java.util.Map;

public record PlayerSnapshot(
        Long sessionId,
        String nickname,
        int x,
        int y,
        int z,
        int rotation,
        Map<String, Object> avatarConfig
) {}
