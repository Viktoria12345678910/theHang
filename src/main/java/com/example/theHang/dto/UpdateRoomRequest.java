package com.example.theHang.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateRoomRequest(
        @NotBlank(message = "Wall colour must not be blank")
        @Size(max = 32, message = "Wall colour must be at most 32 characters")
        String wallColour
) {}
