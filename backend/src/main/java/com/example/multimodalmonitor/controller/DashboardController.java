package com.example.multimodalmonitor.controller;

import com.example.multimodalmonitor.common.ApiResponse;
import com.example.multimodalmonitor.dto.DashboardDtos;
import com.example.multimodalmonitor.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
  private final DashboardService dashboardService;

  public DashboardController(DashboardService dashboardService) {
    this.dashboardService = dashboardService;
  }

  @GetMapping("/summary")
  public ApiResponse<DashboardDtos.Summary> summary() {
    return ApiResponse.success(dashboardService.summary());
  }
}
