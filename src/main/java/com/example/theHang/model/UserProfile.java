package com.example.theHang.model

import lombok.AccessLevel
import lombok.Getter;
import lombok.Setter;

import jakarta.persistance.*;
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

  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  @Getter @Setter List<Accessory> accessories;

  public UserProfile() {}

  public UserProfile(String nickname, boolean perm, String avatarColour, List<Accessory> accessories){
    this.nickname = nickname;
    this.perm = perm;
    this.avatarColour = avatarColour;
    this.accessories = accessories;
  }
}
