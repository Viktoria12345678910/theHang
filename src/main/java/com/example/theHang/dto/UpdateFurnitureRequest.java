package com.example.theHang.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(description = "Payload for updating furniture placement, colour, or type")
public record UpdateFurnitureRequest(
        @Schema(description = "Furniture type", example = "chair")
        @Size(max = 64, message = "Type must be at most 64 characters")
        String type,

        @Schema(description = "Hex colour code or colour name", example = "#FFB703")
        @Size(max = 32, message = "Colour must be at most 32 characters")
        String colour,

        @Schema(description = "X coordinate in the room", example = "2")
        Integer x,

        @Schema(description = "Y coordinate in the room", example = "0")
        Integer y,

        @Schema(description = "Z coordinate in the room", example = "-1")
        Integer z,

        @Schema(description = "Rotation angle", example = "90")
        Integer rotation
) {}
