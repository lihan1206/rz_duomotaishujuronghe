package com.example.multimodalmonitor.dto;

import java.time.LocalDateTime;

public class AlertDtos {
  public record AlertView(
      Long id,
      Long recordId,
      String alertLevel,
      String message,
      Boolean handled,
      LocalDateTime handledAt,
      LocalDateTime createdAt
  ) {}
}
