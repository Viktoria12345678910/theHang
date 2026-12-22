package com.example.theHang.service;

import com.example.theHang.dto.PageResponse;
import com.example.theHang.dto.DefaultRoom;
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
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import com.example.theHang.model.Player;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private Map<Long, Player> activePlayers = new ConcurrentHashMap<>();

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
        String wallColour = request.wallColour();
        room.setWallColour(wallColour);
        Room saved = roomRepository.save(room);
        return RoomDTO.fromEntity(saved);
    }

    @Transactional
    @CachePut(cacheNames = "rooms", key = "#id")
    public RoomDTO updateRoomByOwnerId(Long ownerId, UpdateRoomRequest request) {
        Room room = roomRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found: " + ownerId));
        String wallColour = request.wallColour();
        room.setWallColour(wallColour);
        Room saved = roomRepository.save(room);
        return RoomDTO.fromEntity(saved);
    }

    @Transactional
    public RoomDTO resetRoom(Long roomId){
      Room room = roomRepository.findById(roomId)
        .orElseThrow(() -> new EntityNotFoundException("Room not found: "+roomId));
      room.setWallColour(DefaultRoom.DEFAULT_WALL_COLOUR);
      return RoomDTO.fromEntity(room);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "rooms", key = "#roomId")
    public RoomDTO getRoomById(Long roomId) {
      if (roomId == null) {
        throw new IllegalArgumentException("Room id must not be null");
      }
      Room room = roomRepository.findById(roomId).orElseThrow(() -> new EntityNotFoundException("Room not found: " + roomId));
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

    public void addPlayer(Player player){
      if(player != null && player.getSessionId() != null){
        activePlayers.put(player.getSessionId(), player);
      }
    }

    public Optional<Player> getPlayer(Long sessionId){
      return Optional.ofNullable(activePlayers.get(sessionId));
    }

    public List<Player> getPlayersInRoom(Long roomId) {
      if (roomId == null) return List.of();
      return activePlayers.values().stream()
            .filter(p -> roomId.equals(p.getCurrentRoomId()))
            .toList();
    }

    public Optional<Player> removePlayer(Long sessionId) {
        if (sessionId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(activePlayers.remove(sessionId));
    }

    public Optional<Long> switchRoom(Long sessionId, Long newRoomId) {
        Player player = activePlayers.get(sessionId);
        if (player == null) {
            return Optional.empty();
        }
        Long oldRoomId = player.getCurrentRoomId();
        player.setCurrentRoomId(newRoomId);
        return Optional.ofNullable(oldRoomId);
    }

    public void updatePosition(Long sessionId, Long roomId, int x, int y, int z, int rotation) {
        Player player = activePlayers.get(sessionId);
        if (player != null && roomId.equals(player.getCurrentRoomId())) {
            player.setX(x);
            player.setY(y);
            player.setZ(z);
            player.setRotation(rotation);
        }
    }
}
