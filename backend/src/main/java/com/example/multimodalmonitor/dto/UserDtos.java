package com.example.multimodalmonitor.dto;

public class UserDtos {
  public record UserView(Long id, String username, String nickname, String role, Boolean enabled) {}
}
