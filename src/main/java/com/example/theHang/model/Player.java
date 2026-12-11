package com.example.theHang.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

public class Player {
 @Getter @Setter Long sessionId;
 @Getter @Setter Long homeRoomId;
 @Getter @Setter Long currentRoomId;
 @Getter @Setter int x;
 @Getter @Setter int y;
 @Getter @Setter int z;
 @Getter @Setter int rotation;
 @Getter @Setter String nickname;
 @Getter @Setter private Map<String, Object> avatarConfig;

 public Player(Long sessionId, Long homeRoomId, Long currentRoomId,  String nickname, Map<String, Object> avatarConfig, int x, int y, int z, int rotation){
  this.sessionId = sessionId;
  this.homeRoomId = homeRoomId;
  this.currentRoomId = currentRoomId;
  this.x = x;
  this.y = y;
  this.z = z;
  this.rotation = rotation;
  this.nickname = nickname;
  this.avatarConfig = avatarConfig;
 }
}
