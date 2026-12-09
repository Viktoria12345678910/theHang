package com.example.theHang.factory;

import com.example.theHang.model.Role;
import com.example.theHang.model.Room;
import com.example.theHang.model.UserProfile;
import org.springframework.stereotype.Component;

@Component
public class UserAccountFactory {
  private static final String DEFAULT_WALL_COLOUR = "#F5E6CC";

  public UserProfile createGuest(String nickname, String avatarColour){
    UserProfile guest = new UserProfile();
    guest.setNickname(nickname);
    guest.setAvatarColour(avatarColour);
    guest.setPerm(false);
    guest.setRole(Role.USER);
    attachDefaultRoom(guest);
    return guest;
  }

  public UserProfile registerUser(String nickname, String avatarColour){
    UserProfile user = new UserProfile();
    user.setNickname(nickname);
    user.setAvatarColour(avatarColour);
    user.setPerm(true);
    user.setRole(Role.USER);
    attachDefaultRoom(user);
    //need to load room from db
    return user;
  }

  private void attachDefaultRoom(UserProfile owner){
    Room room = new Room();
    room.setWallColour(DEFAULT_WALL_COLOUR);
    room.setOwner(owner);
    owner.setRoom(room);
  }
}
