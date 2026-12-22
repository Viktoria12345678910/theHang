package com.example.theHang.repository;

import com.example.theHang.model.Question;
import com.example.theHang.model.Answer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long>, JpaSpecificationExecutor<Answer> {
  List<Answer> findByAnswerContainingIgnoreCase(String anwer);
  List<Answer> findByQuestion(Question question);
  List<Answer> findByQuestionId(Long questionId);
}
