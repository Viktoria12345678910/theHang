package com.example.theHang.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Optional;
import java.util.List;

@Entity
public class Furniture {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Getter @Setter private Long id;

  //chair, wardrobe, bed etc.
  @Getter @Setter private String type;

  @ManyToOne
  @JoinColumn(name = "room_id")
  @Getter @Setter private Room room;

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
