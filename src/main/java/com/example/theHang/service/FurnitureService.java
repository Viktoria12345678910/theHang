package com.example.theHang.service;

import com.example.theHang.dto.CreateFurnitureRequest;
import com.example.theHang.dto.UpdateFurnitureRequest;
import com.example.theHang.dto.FurnitureDTO;
import com.example.theHang.dto.PageResponse;
import com.example.theHang.model.Furniture;
import com.example.theHang.model.Room;
import com.example.theHang.repository.FurnitureRepository;
import com.example.theHang.repository.RoomRepository;
import com.example.theHang.specification.FurnitureSpecification;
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
public class FurnitureService {

    private final FurnitureRepository furnitureRepository;
    private final RoomRepository roomRepository;

    public FurnitureService(FurnitureRepository furnitureRepository, RoomRepository roomRepository) {
        this.furnitureRepository = furnitureRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "furniture", key = "'all:' + #pageable.pageNumber + ':' + #pageable.pageSize + ':' + #pageable.sort.toString()")
    public PageResponse<FurnitureDTO> getFurniture(Pageable pageable) {
        Page<FurnitureDTO> page = furnitureRepository.findAll(pageable).map(FurnitureDTO::fromEntity);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = "furnitureSearch",
            key = "#roomId + ':' + (#type == null ? '' : #type.toLowerCase()) + ':' + (#colour == null ? '' : #colour.toLowerCase()) + ':' + #pageable.pageNumber + ':' + #pageable.pageSize + ':' + #pageable.sort.toString()"
    )
    public PageResponse<FurnitureDTO> searchFurniture(Long roomId, String type, String colour, Pageable pageable) {
        Specification<Furniture> spec = Specification.where(FurnitureSpecification.hasRoomId(roomId))
                .and(FurnitureSpecification.hasType(type))
                .and(FurnitureSpecification.hasColour(colour));
        Page<FurnitureDTO> page = furnitureRepository.findAll(spec, pageable).map(FurnitureDTO::fromEntity);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "furnitureById", key = "#id")
    public FurnitureDTO getFurnitureById(Long id) {
        Furniture item = furnitureRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Furniture not found: " + id));
        return FurnitureDTO.fromEntity(item);
    }

    @Transactional
    @Caching(evict = {
        @CacheEvict(cacheNames = "furniture", allEntries = true),
        @CacheEvict(cacheNames = "furnitureSearch", allEntries = true),
        @CacheEvict(cacheNames = "rooms", allEntries = true)
    })
    public FurnitureDTO createFurniture(Long roomId, CreateFurnitureRequest request) {
      Room room = roomRepository.findById(roomId)
            .orElseThrow(() -> new EntityNotFoundException("Room not found: " + roomId));

      Furniture item = new Furniture();
      item.setRoom(room);
      item.setType(request.type());
      item.setColour(request.colour());
      item.setX((int) Math.round(request.x()));
      item.setY((int) Math.round(request.y()));
      item.setZ((int) Math.round(request.z()));
      item.setRotation((int) Math.round(request.rotation()));
      Furniture saved = furnitureRepository.save(item);
      return FurnitureDTO.fromEntity(saved);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "furniture", allEntries = true),
            @CacheEvict(cacheNames = "furnitureSearch", allEntries = true),
            @CacheEvict(cacheNames = "furnitureById", key = "#id"),
            @CacheEvict(cacheNames = "rooms", allEntries = true)
    })
    public FurnitureDTO updateFurniture(Long id, UpdateFurnitureRequest request) {
        Furniture item = furnitureRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Furniture not found: " + id));

        if (request.type() != null && !request.type().isBlank()) {
            item.setType(request.type());
        }
        if (request.colour() != null && !request.colour().isBlank()) {
            item.setColour(request.colour());
        }
        if (request.x() != null) {
            item.setX(request.x());
        }
        if (request.y() != null) {
            item.setY(request.y());
        }
        if (request.z() != null) {
            item.setZ(request.z());
        }
        if (request.rotation() != null) {
            item.setRotation(request.rotation());
        }

        Furniture saved = furnitureRepository.save(item);
        return FurnitureDTO.fromEntity(saved);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "furniture", allEntries = true),
            @CacheEvict(cacheNames = "furnitureSearch", allEntries = true),
            @CacheEvict(cacheNames = "furnitureById", key = "#id"),
            @CacheEvict(cacheNames = "rooms", allEntries = true)
    })
    public void deleteFurniture(Long id) {
        Furniture item = furnitureRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Furniture not found: " + id));
        furnitureRepository.delete(item);
    }
}

