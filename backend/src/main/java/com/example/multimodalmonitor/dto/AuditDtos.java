package com.example.multimodalmonitor.dto;

import java.time.LocalDateTime;

public class AuditDtos {
  public record AuditView(
      Long id,
      String username,
      String actionType,
      String targetType,
      String targetId,
      String detail,
      LocalDateTime createdAt
  ) {}
}
