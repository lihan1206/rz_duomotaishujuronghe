package com.example.multimodalmonitor.controller;

import com.example.multimodalmonitor.common.ApiResponse;
import com.example.multimodalmonitor.dto.UserDtos;
import com.example.multimodalmonitor.service.UserService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @GetMapping
  public ApiResponse<List<UserDtos.UserView>> list() {
    return ApiResponse.success(userService.list());
  }
}
