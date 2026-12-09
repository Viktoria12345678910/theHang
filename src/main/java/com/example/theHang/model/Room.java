package com.example.theHang.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Optional;
import java.util.List;

@Entity
public class Room {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  
  @Getter @Setter private Long id;
  
  @OneToMany(mappedBy="room", cascade = CascadeType.ALL, orphanRemoval = true)
  @Getter @Setter private List<Furniture> furniture;
  
  @Getter @Setter private String wallColour;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name="user_id", nullable = false, unique = true)
  @Getter @Setter private UserProfile owner;

  public Room(){}

  public Room(List<Furniture> furniture, String wallColour, UserProfile user) {
    this.furniture = furniture;
    this.wallColour = wallColour;
    this.owner = user;
  }
}
