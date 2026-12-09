package com.example.theHang.dto;

import com.example.theHang.model.Accessory;

import java.util.List;

public record AccessoryDTO(
        Long id,
        String type,
        List<String> colours,
        String pattern
) {
    public static AccessoryDTO fromEntity(Accessory accessory) {
        return new AccessoryDTO(
          accessory.getId(),
          accessory.getType(),
          accessory.getColours(),
          accessory.getPattern()
        );
    }
}
