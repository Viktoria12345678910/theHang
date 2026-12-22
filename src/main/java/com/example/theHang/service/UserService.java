package com.example.theHang.service;

import com.example.theHang.controller.UserController.CreateUserRequest;
import com.example.theHang.controller.UserController.UpdateUserRequest;
import com.example.theHang.repository.RoomRepository;
import com.example.theHang.dto.PageResponse;
import com.example.theHang.dto.UserProfileDTO;
import com.example.theHang.factory.UserAccountFactory;
import com.example.theHang.model.UserProfile;
import com.example.theHang.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserAccountFactory userAccountFactory;
    private final RoomRepository roomRepository;

    public UserService(UserRepository userRepository, UserAccountFactory userAccountFactory, RoomRepository roomRepository) {
        this.userRepository = userRepository;
        this.userAccountFactory = userAccountFactory;
        this.roomRepository = roomRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = "users",
            key = "'all:' + #pageable.pageNumber + ':' + #pageable.pageSize + ':' + #pageable.sort.toString()"
    )
    public PageResponse<UserProfileDTO> getUsers(Pageable pageable) {
        Page<UserProfileDTO> page = userRepository.findAll(pageable).map(UserProfileDTO::fromEntity);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = "usersSearch",
            key = "(#nickname == null ? '' : #nickname.toLowerCase()) + ':' + (#avatarColour == null ? '' : #avatarColour.toLowerCase()) + ':' + #pageable.pageNumber + ':' + #pageable.pageSize + ':' + #pageable.sort.toString()"
    )
    public PageResponse<UserProfileDTO> searchUsers(String nickname, String avatarColour, Pageable pageable) {
        Specification<UserProfile> spec = (root, query, cb) -> cb.conjunction();
        if (nickname != null && !nickname.isBlank()) {
            String pattern = "%" + nickname.toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("nickname")), pattern));
        }
        if (avatarColour != null && !avatarColour.isBlank()) {
            String colour = avatarColour.toLowerCase();
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("avatarColour")), colour));
        }

        Page<UserProfileDTO> page = userRepository.findAll(spec, pageable).map(UserProfileDTO::fromEntity);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "userById", key = "#id")
    public UserProfileDTO getUserById(Long id) {
        UserProfile user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
        return UserProfileDTO.fromEntity(user);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "users", allEntries = true),
            @CacheEvict(cacheNames = "usersSearch", allEntries = true)
    })
    public UserProfileDTO createUser(CreateUserRequest request) {
        boolean isPermanent = Boolean.TRUE.equals(request.permanent());
        UserProfile profile = isPermanent
                ? userAccountFactory.registerUser(request.nickname(), request.avatarColour())
                : userAccountFactory.createGuest(request.nickname(), request.avatarColour());

        UserProfile saved = userRepository.save(profile);
        return UserProfileDTO.fromEntity(saved);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "users", allEntries = true),
            @CacheEvict(cacheNames = "usersSearch", allEntries = true),
            @CacheEvict(cacheNames = "userById", key = "#id")
    })
    public UserProfileDTO updateUser(Long id, UpdateUserRequest request) {
        UserProfile user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));

        if (request.nickname() != null && !request.nickname().isBlank()) {
            user.setNickname(request.nickname());
        }
        if (request.avatarColour() != null && !request.avatarColour().isBlank()) {
            user.setAvatarColour(request.avatarColour());
        }
        UserProfile saved = userRepository.save(user);
        return UserProfileDTO.fromEntity(saved);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "users", allEntries = true),
            @CacheEvict(cacheNames = "usersSearch", allEntries = true),
            @CacheEvict(cacheNames = "userById", key = "#id")
    })
    public void deleteUser(Long id) {
        UserProfile user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
        roomRepository.findByOwnerId(id).ifPresent(roomRepository::delete);
        userRepository.delete(user);
    }
}
