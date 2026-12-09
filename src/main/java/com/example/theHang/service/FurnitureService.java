package com.example.theHang.service;

import com.example.theHang.dto.FurnitureDTO;
import com.example.theHang.dto.PageResponse;
import com.example.theHang.model.Furniture;
import com.example.theHang.repository.FurnitureRepository;
import com.example.theHang.specification.FurnitureSpecification;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FurnitureService {

    private final FurnitureRepository furnitureRepository;

    public FurnitureService(FurnitureRepository furnitureRepository) {
        this.furnitureRepository = furnitureRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "furniture", key = "#pageable")
    public PageResponse<FurnitureDTO> getFurniture(Pageable pageable) {
        Page<FurnitureDTO> page = furnitureRepository.findAll(pageable).map(FurnitureDTO::fromEntity);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "furniture", key = "#pageable")
    public PageResponse<FurnitureDTO> searchFurniture(Long roomId, String type, String colour, Pageable pageable) {
        Specification<Furniture> spec = Specification.where(FurnitureSpecification.hasRoomId(roomId))
                .and(FurnitureSpecification.hasType(type))
                .and(FurnitureSpecification.hasColour(colour));
        Page<FurnitureDTO> page = furnitureRepository.findAll(spec, pageable).map(FurnitureDTO::fromEntity);
        return PageResponse.from(page);
    }
}
