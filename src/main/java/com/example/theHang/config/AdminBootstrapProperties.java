package com.example.theHang.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.admin")
public record AdminBootstrapProperties(
        boolean enabled,
        String nickname,
        String avatarColour
) {}
