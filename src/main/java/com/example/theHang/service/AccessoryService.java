package com.example.theHang.service;

import com.example.theHang.controller.AccessoryController.CreateAccessoryRequest;
import com.example.theHang.controller.AccessoryController.UpdateAccessoryRequest;
import com.example.theHang.dto.AccessoryDTO;
import com.example.theHang.dto.PageResponse;
import com.example.theHang.dto.UserProfileDTO;
import com.example.theHang.model.Accessory;
import com.example.theHang.model.UserProfile;
import com.example.theHang.repository.AccessoryRepository;
import com.example.theHang.repository.UserRepository;
import com.example.theHang.specification.AccessorySpecification;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AccessoryService {

    private final AccessoryRepository accessoryRepository;
    private final UserRepository userRepository;

    public AccessoryService(AccessoryRepository accessoryRepository, UserRepository userRepository) {
        this.accessoryRepository = accessoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = "accessories",
            key = "'all:' + #pageable.pageNumber + ':' + #pageable.pageSize + ':' + #pageable.sort.toString()"
    )
    public PageResponse<AccessoryDTO> getAccessories(Pageable pageable) {
        Page<AccessoryDTO> page = accessoryRepository.findAll(pageable).map(AccessoryDTO::fromEntity);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = "accessoriesSearch",
            key = "(#type == null ? '' : #type.toLowerCase()) + ':' + (#pattern == null ? '' : #pattern.toLowerCase()) + ':' + (#colour == null ? '' : #colour.toLowerCase()) + ':' + #pageable.pageNumber + ':' + #pageable.pageSize + ':' + #pageable.sort.toString()"
    )
    public PageResponse<AccessoryDTO> searchAccessories(String type, String pattern, String colour, Pageable pageable) {
        List<String> colours = (colour == null || colour.isBlank()) ? null : List.of(colour);
        Specification<Accessory> spec = Specification.where(AccessorySpecification.hasType(type))
                .and(AccessorySpecification.hasPattern(pattern))
                .and(AccessorySpecification.hasColours(colours));
        Page<AccessoryDTO> page = accessoryRepository.findAll(spec, pageable).map(AccessoryDTO::fromEntity);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "accessoryById", key = "#id")
    public AccessoryDTO getAccessoryById(Long id) {
        Accessory accessory = accessoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Accessory not found: " + id));
        return AccessoryDTO.fromEntity(accessory);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "accessories", allEntries = true),
            @CacheEvict(cacheNames = "accessoriesSearch", allEntries = true)
    })
    public AccessoryDTO createAccessory(CreateAccessoryRequest request) {
      Accessory accessory = new Accessory();
      accessory.setType(request.type());
      accessory.setColours(request.colours() == null ? new ArrayList<>() : new ArrayList<>(request.colours()));
      accessory.setPattern(request.pattern());

      Accessory saved = accessoryRepository.save(accessory);
      return AccessoryDTO.fromEntity(saved);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "accessories", allEntries = true),
            @CacheEvict(cacheNames = "accessoriesSearch", allEntries = true),
            @CacheEvict(cacheNames = "accessoryById", key = "#id"),
            @CacheEvict(cacheNames = "users", allEntries = true)
    })
    public AccessoryDTO updateAccessory(Long id, UpdateAccessoryRequest request) {
        Accessory accessory = accessoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Accessory not found: " + id));

        if (request.type() != null && !request.type().isBlank()) {
            accessory.setType(request.type());
        }
        if (request.colours() != null) {
            accessory.setColours(new ArrayList<>(request.colours()));
        }
        if (request.pattern() != null) {
            accessory.setPattern(request.pattern());
        }

        Accessory saved = accessoryRepository.save(accessory);
        return AccessoryDTO.fromEntity(saved);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "accessories", allEntries = true),
            @CacheEvict(cacheNames = "accessoriesSearch", allEntries = true),
            @CacheEvict(cacheNames = "accessoryById", key = "#id"),
            @CacheEvict(cacheNames = "users", allEntries = true)
    })
    public void deleteAccessory(Long id) {
        Accessory accessory = accessoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Accessory not found: " + id));
        accessoryRepository.delete(accessory);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "users", allEntries = true),
            @CacheEvict(cacheNames = "accessoryById", key = "#accessoryId")
    })
    public UserProfileDTO equipAccessory(Long accessoryId, Long userId) {
        Accessory accessory = accessoryRepository.findById(accessoryId)
                .orElseThrow(() -> new EntityNotFoundException("Accessory not found: " + accessoryId));
        UserProfile user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        if (!user.getAccessories().contains(accessory)) {
            user.getAccessories().add(accessory);
        }
        accessory.setUser(user);

        UserProfile saved = userRepository.save(user);
        return UserProfileDTO.fromEntity(saved);
    }
}

