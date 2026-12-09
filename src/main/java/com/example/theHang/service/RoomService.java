package com.example.theHang.service;

import com.example.theHang.dto.PageResponse;
import com.example.theHang.dto.RoomDTO;
import com.example.theHang.dto.UpdateRoomRequest;
import com.example.theHang.model.Room;
import com.example.theHang.model.UserProfile;
import com.example.theHang.repository.RoomRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "rooms", key = "#pageable")
    public PageResponse<RoomDTO> getRooms(Pageable pageable) {
        Page<RoomDTO> page = roomRepository.findAll(pageable).map(RoomDTO::fromEntity);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "rooms", key = "#ownerId")
    public RoomDTO getRoomByOwnerId(Long ownerId) {
        Room room = roomRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found for " + ownerId));
        return RoomDTO.fromEntity(room);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "rooms", key = "#owner.id")
    public RoomDTO getRoomByOwner(UserProfile owner) {
        Room room = roomRepository.findByOwnerId(owner.getId())
                .orElseThrow(() -> new EntityNotFoundException("Room not found for " + owner));
        return RoomDTO.fromEntity(room);
    }

    @Transactional
    @CachePut(cacheNames = "rooms", key = "#id")
    public RoomDTO updateRoom(Long id, UpdateRoomRequest request) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Room not found: " + id));
        room.setWallColour(request.wallColour());
        Room saved = roomRepository.save(room);
        return RoomDTO.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "rooms", key = "#roomId")
    public RoomDTO getRoomById(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found: " + roomId));
        return RoomDTO.fromEntity(room);
    }

    @CachePut(cacheNames = "rooms", key = "#result.id()")
    @Transactional
    public RoomDTO updateWallColour(Long roomId, String newColour) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found: " + roomId));
        room.setWallColour(newColour);
        Room saved = roomRepository.save(room);
        return RoomDTO.fromEntity(saved);
    }

    @CacheEvict(cacheNames = "rooms", key = "#roomId")
    @Transactional
    public void deleteRoom(Long roomId) {
        roomRepository.deleteById(roomId);
    }
}
