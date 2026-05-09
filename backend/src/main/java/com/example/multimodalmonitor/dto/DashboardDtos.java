package com.example.multimodalmonitor.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class DashboardDtos {
  public record Summary(
      long totalRecords,
      long todayRecords,
      long unhandledAlerts,
      Map<String, Long> riskCount,
      List<TrendPoint> trend,
      List<RecordCard> latestRecords,
      List<AlertCard> latestAlerts,
      List<UserCard> users
  ) {}

  public record TrendPoint(String date, long value) {}

  public record RecordCard(Long id, String sourceName, String riskLevel, String fusionSummary, LocalDateTime createdAt) {}

  public record AlertCard(Long id, String alertLevel, String message, Boolean handled, LocalDateTime createdAt) {}

  public record UserCard(Long id, String username, String nickname, String role, Boolean enabled) {}
}
