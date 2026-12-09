package com.example.theHang.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Optional;
import java.util.List;

@Entity
public class Question{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Getter @Setter private Long id;

  @Getter @Setter private String question;
  
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "form_id", nullable = false)
  @Getter @Setter private Form form;

  public Question(){}

  public Question(String question, Form form){
    this.question = question;
    this.form = form;
  }
}
