package com.example.theHang.service;

import com.example.theHang.model.Role;
import com.example.theHang.model.UserProfile;
import com.example.theHang.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
public class RoleService {

    public static final long MAX_ADMINS = 1;
    public static final long MAX_MODERATORS = 10;

    private final UserRepository userRepo;

    public RoleService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Transactional
    @CachePut(cacheNames = "role", key = "#result.id()")
    public UserProfile assignRole(Long targetUserId, Role newRole) {
        UserProfile target = userRepo.findById(targetUserId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + targetUserId));

        if (target.getRole() == newRole) {
            return target;
        }

        if (newRole == Role.ADMIN) {
            long adminCount = userRepo.countByRole(Role.ADMIN);
            if (adminCount >= MAX_ADMINS) {
                throw new IllegalStateException("Instance already has the maximum allowed number of admins (" + MAX_ADMINS + ")");
            }
        } else if (newRole == Role.MODERATOR) {
            long modCount = userRepo.countByRole(Role.MODERATOR);
            if (modCount >= MAX_MODERATORS) {
                throw new IllegalStateException("Instance already has the maximum number of mods (" + MAX_MODERATORS + ")");
            }
        }

        target.setRole(newRole);
        return userRepo.save(target);
    }

    @Transactional(readOnly = true)
    public Role showRole(Long userId){
      UserProfile user = userRepo.findById(userId)
        .orElseThrow(() -> new EntityNotFoundException("usr not found: "+userId));
      Role role = user.getRole();
      return role;
    }
}
