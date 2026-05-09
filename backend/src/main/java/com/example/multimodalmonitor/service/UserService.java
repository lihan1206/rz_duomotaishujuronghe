package com.example.multimodalmonitor.service;

import com.example.multimodalmonitor.dto.UserDtos;
import com.example.multimodalmonitor.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class UserService {
  private final UserRepository userRepository;

  public UserService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  public List<UserDtos.UserView> list() {
    return userRepository.findAll().stream()
        .map(user -> new UserDtos.UserView(
            user.getId(),
            user.getUsername(),
            user.getNickname(),
            user.getRole().getName(),
            user.getEnabled()
        ))
        .toList();
  }
}
