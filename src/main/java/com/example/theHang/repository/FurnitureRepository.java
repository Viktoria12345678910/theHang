package com.example.theHang.repository;

import com.example.theHang.model.UserProfile;
import com.example.theHang.model.Furniture;
import com.example.theHang.model.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FurnitureRepository extends JpaRepository<Furniture, Long>, JpaSpecificationExecutor<Furniture> {
  List<Furniture> findByType(String type);
  List<Furniture> findByColour(String colour);
}
