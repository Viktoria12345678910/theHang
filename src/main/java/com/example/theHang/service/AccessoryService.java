package com.example.theHang.service;

import com.example.theHang.model.Accessory;
import com.example.theHang.model.UserProfile;
import com.example.theHang.repository.AccessoryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import com.example.theHang.specification.AccessorySpecification;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.CacheEvict;
import java.util.List;
import org.springframework.data.domain.Pageable;
import com.example.theHang.dto.PageResponse;
import com.example.theHang.dto.AccessoryDTO;

@Service
public class AccessoryService {
 private final AccessoryRepository accessoryRepo;

 public AccessoryService(AccessoryRepository accessoryRepo){
    this.accessoryRepo = accessoryRepo;
 }
    
  @Transactional(readOnly = true)
  @Cacheable(cacheNames = "furniture", key = "#pageable")
  public PageResponse<AccessoryDTO> getAccessories(Pageable pageable) {
    Page<AccessoryDTO> page = accessoryRepo.findAll(pageable).map(AccessoryDTO::fromEntity);
    return PageResponse.from(page);
  }

  @Transactional(readOnly = true)
  @Cacheable(cacheNames = "furniture", key = "#pageable")
  public PageResponse<AccessoryDTO> searchAccessories(String type, List<String> colours, String pattern, Pageable pageable){
    Specification<Accessory> spec = Specification
                                                 .where(AccessorySpecification.hasType(type))
                                                 .and(AccessorySpecification.hasColours(colours))
                                                 .and(AccessorySpecification.hasPattern(pattern));
    Page<AccessoryDTO> page = accessoryRepo.findAll(spec, pageable).map(AccessoryDTO::fromEntity);
    return PageResponse.from(page);
  }
}
