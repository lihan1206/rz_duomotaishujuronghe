package com.example.multimodalmonitor.service;

import com.example.multimodalmonitor.common.AppException;
import com.example.multimodalmonitor.dto.AuthDtos;
import com.example.multimodalmonitor.entity.UserEntity;
import com.example.multimodalmonitor.repository.UserRepository;
import com.example.multimodalmonitor.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  @Transactional(readOnly = true)
  public AuthDtos.LoginResponse login(AuthDtos.LoginRequest request) {
    UserEntity user = userRepository.findByUsername(request.username())
        .orElseThrow(() -> new AppException("用户名或密码错误"));
    if (!Boolean.TRUE.equals(user.getEnabled()) || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new AppException("用户名或密码错误");
    }
    String token = jwtService.generate(user.getUsername(), user.getRole().getName(), user.getNickname());
    return new AuthDtos.LoginResponse(token, user.getUsername(), user.getNickname(), user.getRole().getName(), user.getNickname().substring(0, 1));
  }
}
