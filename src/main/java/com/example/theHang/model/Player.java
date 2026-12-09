package com.example.theHang.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

public class Player {
 @Getter @Setter Long sessionId;
 @Getter @Setter Long roomId;
 @Getter @Setter Long currentRoomId;
 @Getter @Setter Long x;
 @Getter @Setter Long y;
 @Getter @Setter Long z;
 @Getter @Setter Long rotation;
 @Getter @Setter String nickname;
 @Getter @Setter private Map<String, Object> avatarConfig;

 public Player(Long sessionId, Long roomId, Long currentRoomId, Long x, Long y, Long z, Long rotation, String nickname, Map<String, Object> avatarConfig){
  this.sessionId = sessionId;
  this.roomId = roomId;
  this.currentRoomId = currentRoomId != null ? currentRoomId : roomId;
  this.x = x;
  this.y = y;
  this.z = z;
  this.rotation = rotation;
  this.nickname = nickname;
  this.avatarConfig = avatarConfig;
 }
}
