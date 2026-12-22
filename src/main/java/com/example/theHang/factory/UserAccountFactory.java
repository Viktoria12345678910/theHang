package com.example.theHang.factory;

import com.example.theHang.model.Role;
import com.example.theHang.model.Room;
import com.example.theHang.dto.DefaultRoom;
import com.example.theHang.model.UserProfile;
import com.example.theHang.service.UserService;
import org.springframework.stereotype.Component;

@Component
public class UserAccountFactory {

  public UserProfile createGuest(String nickname, String avatarColour){
    UserProfile guest = new UserProfile();
    guest.setNickname(nickname);
    guest.setAvatarColour(avatarColour);
    guest.setRole(Role.USER);
    attachDefaultRoom(guest);
    return guest;
  }

  public UserProfile registerUser(String nickname, String avatarColour){
    UserProfile user = new UserProfile();
    user.setNickname(nickname);
    user.setAvatarColour(avatarColour);
    user.setRole(Role.USER);
    attachDefaultRoom(user);
    return user;
  }

  private void attachDefaultRoom(UserProfile owner){
    Room room = new Room();
    room.setWallColour(DefaultRoom.DEFAULT_WALL_COLOUR);
    room.setOwner(owner);
    owner.setRoom(room);
  }
}
