package com.example.theHang.repository;

import com.example.theHang.model.UserProfile;
import com.example.theHang.model.Form;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FormRepository extends JpaRepository<Form, Long>, JpaSpecificationExecutor<Form> {
  Page<Form> findByCreator_IdAndAnswerer_Id(Long creatorId, Long answererId, Pageable pageable);
  Page<Form> findByCreator_Id(Long creatorId, Pageable pageable);
  Page<Form> findByAnswerer_Id(Long answererId, Pageable pageable);
}
