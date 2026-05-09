package com.example.multimodalmonitor.controller;

import com.example.multimodalmonitor.common.ApiResponse;
import com.example.multimodalmonitor.dto.AlertDtos;
import com.example.multimodalmonitor.security.SecurityUtils;
import com.example.multimodalmonitor.service.AlertQueryService;
import com.example.multimodalmonitor.service.AlertService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
  private final AlertQueryService alertQueryService;
  private final AlertService alertService;

  public AlertController(AlertQueryService alertQueryService, AlertService alertService) {
    this.alertQueryService = alertQueryService;
    this.alertService = alertService;
  }

  @GetMapping
  public ApiResponse<List<AlertDtos.AlertView>> all() {
    return ApiResponse.success(alertQueryService.all());
  }

  @PostMapping("/{id}/handle")
  public ApiResponse<Void> handle(@PathVariable Long id) {
    alertService.handle(id, SecurityUtils.currentUsername().orElse("系统"));
    return ApiResponse.success("处理成功", null);
  }
}
