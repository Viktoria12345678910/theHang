package com.example.theHang.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Optional;
import java.util.List;

@Entity
public class Answer{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Getter @Setter private Long id;

  @Getter @Setter private String answer;
  
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "question_id", nullable = false)
  @Getter @Setter private Question question;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "answerer_id", nullable = false)
  @Getter @Setter private UserProfile answerer;

  public Answer(){}

  public Answer(String answer, Question question){
    this.answer = answer;
    this.question = question;
  }
}
