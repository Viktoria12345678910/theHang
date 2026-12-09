package com.example.theHang.dto;

import com.example.theHang.validation.ValidHexColour;

import jakarta.validation.constraints.*;

public record CreateFurnitureRequest(
        @NotBlank(message = "Furniture type is required")
        @Size(min = 2, max = 40, message = "Type must be between 2 and 40 characters")
        String type,

        @NotBlank(message = "Colour is required")
        @ValidHexColour
        String colour,

        @DecimalMin(value = "-50.0", message = "X coordinate out of room bounds")
        @DecimalMax(value = "50.0", message = "X coordinate out of room bounds")
        double x,

        @DecimalMin(value = "0.0", message = "Y coordinate cannot be below floor")
        @DecimalMax(value = "20.0", message = "Y coordinate out of room bounds")
        double y,

        @DecimalMin(value = "-50.0", message = "Z coordinate out of room bounds")
        @DecimalMax(value = "50.0", message = "Z coordinate out of room bounds")
        double z,

        @DecimalMin(value = "-360.0")
        @DecimalMax(value = "360.0")
        double rotation
) {}
