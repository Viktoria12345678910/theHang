package com.example.theHang.model

import lombok.AccessLevel
import lombok.Getter;
import lombok.Setter;

import jakarta.persistance.*;
import java.util.List;

@Entity
public class Question{
  @Id
  @GeneratedValue(strategy = GenerationStrategy.IDENTITY)
  @Getter @Setter private Long id;

  @Getter @Setter private String question;
  
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "form_id", nullable = false)
  @JsonIgnore
  private Form form;

  public Question(){}

  public Question(String question, Form form){
    this.question = question;
    this.form = form;
  }
}
