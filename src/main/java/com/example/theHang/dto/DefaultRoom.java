package com.example.theHang.dto;

public record DefaultRoom(String wallColour) {
    public static final String DEFAULT_WALL_COLOUR = "#F5E6CC";

    public static DefaultRoom defaultRoom() {
        return new DefaultRoom(DEFAULT_WALL_COLOUR);
    }
}
