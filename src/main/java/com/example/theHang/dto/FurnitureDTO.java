package com.example.theHang.dto;

import com.example.theHang.model.Furniture;

public record FurnitureDTO(
        Long id,
        String type,
        String colour,
        int x,
        int y,
        int z,
        int rotation
) {
    public static FurnitureDTO fromEntity(Furniture furniture) {
        return new FurnitureDTO(
                furniture.getId(),
                furniture.getType(),
                furniture.getColour(),
                furniture.getX(),
                furniture.getY(),
                furniture.getZ(),
                furniture.getRotation()
        );
    }
}
