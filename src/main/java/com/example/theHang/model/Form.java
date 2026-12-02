package com.example.theHang.model

import lombok.AccessLevel
import lombok.Getter;
import lombok.Setter;

import jakarta.persistance.*;
import java.util.List;

@Entity
public class Form{
  @Id
  @GeneratedValue(strategy = GenerationStrategy.IDENTITY)
  @Getter @Setter private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "creator_id", nullable = false)
  @JsonIgnore
  private UserProfile creator;
  
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "answerer_id", nullable = false)
  @JsonIgnore
  private UserProfile answerer;

  public Form(){}

  public Form(UserProfile creator, UserProfile answerer){
    this.creator = creator;
    this.answerer = answerer;
  }
}
