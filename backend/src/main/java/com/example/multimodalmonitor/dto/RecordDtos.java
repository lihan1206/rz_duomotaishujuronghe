package com.example.multimodalmonitor.dto;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RecordDtos {
  public record CreateRecordRequest(
      @NotBlank(message = "请选择数据类型") String dataType,
      @NotBlank(message = "请输入来源名称") String sourceName,
      String textContent,
      BigDecimal sensorTemperature,
      BigDecimal sensorHumidity,
      BigDecimal sensorLight
  ) {}

  public record RecordView(
      Long id,
      String dataType,
      String sourceName,
      String fileName,
      String fileUrl,
      String textContent,
      BigDecimal sensorTemperature,
      BigDecimal sensorHumidity,
      BigDecimal sensorLight,
      String fusionSummary,
      String riskLevel,
      String status,
      String createdBy,
      LocalDateTime createdAt
  ) {}
}
