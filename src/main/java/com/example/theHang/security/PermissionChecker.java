package com.example.theHang.security;

import com.example.theHang.exception.ForbiddenException;
import com.example.theHang.model.Role;
import org.springframework.stereotype.Component;

@Component
public class PermissionChecker {

    public void requireStaff(Role actorRole) {
        if (actorRole != Role.MODERATOR && actorRole != Role.ADMIN) {
            throw new ForbiddenException("Moderator or admin privileges required");
        }
    }

    public void requireAdmin(Role actorRole) {
        if (actorRole != Role.ADMIN) {
            throw new ForbiddenException("Admin privileges required");
        }
    }

    public void requireOwnerOrStaff(Long ownerId, Long actorId, Role actorRole) {
        boolean isOwner = ownerId != null && ownerId.equals(actorId);
        boolean isStaff = actorRole == Role.MODERATOR || actorRole == Role.ADMIN;
        if (!isOwner && !isStaff) {
            throw new ForbiddenException("You do not have permission to modify this resource");
        }
    }
}
