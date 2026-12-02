package com.example.theHang.model

import lombok.AccessLevel
import lombok.Getter;
import lombok.Setter;

import jakarta.persistance.*;
import java.util.List;

@Entity
public class Accessory{
  @Id
  @GeneratedValue(strategy = GenerationStrategy.IDENTITY)
  @Getter @Setter private Long id;

  @Getter @Setter String type;

  @Getter @Setter List<String> colours;

  @Getter @Setter String pattern;

  public Accessory(){}

  public Accessory(String type, List<String> colours, String pattern){
    this.type = type;
    this.colours = colours;
    this.pattern = pattern;
  }
}
