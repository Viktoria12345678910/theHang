package com.example.theHang.repository;

import com.example.theHang.model.UserProfile;
import com.example.theHang.model.Accessory;
import com.example.theHang.model.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<UserProfile, Long>, JpaSpecificationExecutor<UserProfile> {
  Optional<UserProfile> findByNickname(String nickname);
  List<UserProfile> findByPerm(boolean perm);
  List<UserProfile> findByAvatarColour(String colour);
  List<UserProfile> findByAccessories(Accessory accessory);
  Page<UserProfile> findByAvatarColour(String colour, Pageable pageable);
  Long findByRole(Role role);
  Long countByRole(Role role);
}
