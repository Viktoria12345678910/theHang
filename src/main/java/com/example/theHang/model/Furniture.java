package com.example.theHang.model

import lombok.AccessLevel
import lombok.Getter;
import lombok.Setter;

import jakarta.persistance.*;
import java.util.List;

@Entity
public class Furniture {
  @Id
  @GeneratedValue(strategy = GenerationStrategy.IDENTITY)
  @Getter @Setter private Long id;

  //chair, wardrobe, bed etc.
  @Getter @Setter private String type;

  @Getter @Setter private String colour;

  @Getter @Setter private int x; 
  
  @Getter @Setter private int y; 
  
  @Getter @Setter private int z; 

  @Getter @Setter private int rotation; 

  public Furniture() {}

  public Furniture(String type, String colour, int x, int y, int z, int rotation){
    this.type = type;
    this.colour = colour;
    this.x = x;
    this.y = y;
    this.z = z;
    this.rotation = rotation;
  }
}
