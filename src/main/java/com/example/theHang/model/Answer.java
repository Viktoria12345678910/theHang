package com.example.theHang.model

import lombok.AccessLevel
import lombok.Getter;
import lombok.Setter;

import jakarta.persistance.*;
import java.util.List;

@Entity
public class Answer{
  @Id
  @GeneratedValue(strategy = GenerationStrategy.IDENTITY)
  @Getter @Setter private Long id;

  @Getter @Setter private String answer;
  
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "question_id", nullable = false)
  @JsonIgnore
  private Question question;

  public Answer(){}

  public Answer(String answer, Question question){
    this.answer = answer;
    this.question = question;
  }
}
