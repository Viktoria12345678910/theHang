package com.example.theHang.dto;

import com.example.theHang.model.Room;

import java.util.List;

public record RoomDTO(
        Long id,
        String wallColour,
        List<FurnitureDTO> furniture,
        Long userId
) {
    public static RoomDTO fromEntity(Room room) {
        List<FurnitureDTO> furnitureDtos = room.getFurniture() == null
                ? List.of()
                : room.getFurniture().stream().map(FurnitureDTO::fromEntity).toList();
        return new RoomDTO(
                room.getId(),
                room.getWallColour(),
                furnitureDtos,
                room.getOwner() != null ? room.getOwner().getId() : null
        );
    }
}
