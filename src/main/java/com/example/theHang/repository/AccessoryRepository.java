package com.example.theHang.repository;

import com.example.theHang.model.UserProfile;
import com.example.theHang.model.Accessory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AccessoryRepository extends JpaRepository<Accessory, Long>, JpaSpecificationExecutor<Accessory> {
  List<Accessory> findByType(String type);
  List<Accessory> findByColours(String colour);
  List<Accessory> findByPattern(String pattern);
}
