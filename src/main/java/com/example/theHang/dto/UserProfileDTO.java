package com.example.theHang.dto;

import com.example.theHang.model.UserProfile;

import java.util.List;

public record UserProfileDTO(
        Long id,
        String nickname,
        boolean perm,
        String avatarColour,
        List<AccessoryDTO> accessories

) {
    public static UserProfileDTO fromEntity(UserProfile user) {
        List<AccessoryDTO> accessoryDtos = user.getAccessories() == null
          ? List.of()
          : user.getAccessories().stream().map(AccessoryDTO::fromEntity).toList();
        return new UserProfileDTO(
                user.getId(),
                user.getNickname(),
                user.isPerm(),
                user.getAvatarColour(),
                accessoryDtos
        );
    }
}
