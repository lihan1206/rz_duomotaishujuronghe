package com.example.multimodalmonitor.controller;

import com.example.multimodalmonitor.common.ApiResponse;
import com.example.multimodalmonitor.dto.AuthDtos;
import com.example.multimodalmonitor.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/login")
  public ApiResponse<AuthDtos.LoginResponse> login(@Valid @RequestBody AuthDtos.LoginRequest request) {
    return ApiResponse.success("登录成功", authService.login(request));
  }
}
