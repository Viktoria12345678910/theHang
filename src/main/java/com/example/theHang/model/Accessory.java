package com.example.theHang.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Optional;
import java.util.List;

@Entity
public class Accessory{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Getter @Setter private Long id;

  @Getter @Setter String type;

  @Getter @Setter List<String> colours;

  @Getter @Setter String pattern;

  @ManyToOne
  @JoinColumn
  @Getter @Setter private UserProfile user;

  public Accessory(){}

  public Accessory(String type, List<String> colours, String pattern){
    this.type = type;
    this.colours = colours;
    this.pattern = pattern;
  }
}
