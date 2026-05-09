package com.example.multimodalmonitor.dto;

import jakarta.validation.constraints.NotBlank;

public class AuthDtos {
  public record LoginRequest(
      @NotBlank(message = "请输入用户名") String username,
      @NotBlank(message = "请输入密码") String password
  ) {}

  public record LoginResponse(String token, String username, String nickname, String role, String avatarText) {}
}
