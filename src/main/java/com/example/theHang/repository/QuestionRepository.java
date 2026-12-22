package com.example.theHang.repository;

import com.example.theHang.model.Question;
import com.example.theHang.model.Form;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long>, JpaSpecificationExecutor<Question> {
  List<Question> findByQuestionContainsIgnoreCase(String question);
  List<Question> findByForm(Form form);
  List<Question> findByFormId(Long formId);
  Page<Question> findByQuestionContainingIgnoreCase(String question, Pageable pageable);
}
