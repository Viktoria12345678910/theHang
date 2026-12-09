package com.example.theHang.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import com.example.theHang.model.Role;
import java.util.Optional;
import java.util.List;

@Entity
public class UserProfile {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Getter @Setter private Long id;

  @Column(unique = true, nullable = false)
  @Getter @Setter private String nickname;
  
  @Getter @Setter private boolean perm;

  @Getter @Setter private String avatarColour;

  @Getter @Setter private String passwordHash;

  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  @Getter @Setter private List<Accessory> accessories;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @Getter @Setter private Role role = Role.USER;

  @OneToOne
  @JoinColumn(name = "room_id")
  @Getter @Setter private Room room;
  
  public UserProfile() {}

  public UserProfile(String nickname, boolean perm, String avatarColour, List<Accessory> accessories){
    this.nickname = nickname;
    this.perm = perm;
    this.avatarColour = avatarColour;
    this.accessories = accessories;
  }
}
