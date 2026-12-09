package com.example.theHang.model;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Optional;

@Entity
public class Form{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Getter @Setter private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "creator_id", nullable = false)
  @Getter @Setter private UserProfile creator;
  
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "answerer_id", nullable = false)
  @Getter @Setter private UserProfile answerer;

  public Form(){}

  public Form(UserProfile creator, UserProfile answerer){
    this.creator = creator;
    this.answerer = answerer;
  }
}
