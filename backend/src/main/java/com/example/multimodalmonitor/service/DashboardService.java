package com.example.multimodalmonitor.service;

import com.example.multimodalmonitor.dto.DashboardDtos;
import com.example.multimodalmonitor.repository.DataRecordRepository;
import com.example.multimodalmonitor.repository.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {
  private final DataRecordRepository dataRecordRepository;
  private final AlertService alertService;
  private final UserRepository userRepository;

  public DashboardService(DataRecordRepository dataRecordRepository, AlertService alertService, UserRepository userRepository) {
    this.dataRecordRepository = dataRecordRepository;
    this.alertService = alertService;
    this.userRepository = userRepository;
  }

  public DashboardDtos.Summary summary() {
    LocalDate today = LocalDate.now(ZoneId.of("Asia/Shanghai"));
    LocalDateTime start = today.atStartOfDay();
    LocalDateTime end = today.atTime(LocalTime.MAX);

    List<DashboardDtos.TrendPoint> trend = today.minusDays(6).datesUntil(today.plusDays(1))
        .map(date -> new DashboardDtos.TrendPoint(date.toString(), dataRecordRepository.countByCreatedAtBetween(date.atStartOfDay(), date.atTime(LocalTime.MAX))))
        .toList();

    Map<String, Long> riskCount = dataRecordRepository.findAll().stream()
        .collect(Collectors.groupingBy(record -> record.getRiskLevel(), Collectors.counting()));

    return new DashboardDtos.Summary(
        dataRecordRepository.count(),
        dataRecordRepository.countByCreatedAtBetween(start, end),
        alertService.unhandledCount(),
        riskCount,
        trend,
        dataRecordRepository.findTop5ByOrderByCreatedAtDesc().stream()
            .map(record -> new DashboardDtos.RecordCard(
                record.getId(),
                record.getSourceName(),
                record.getRiskLevel(),
                record.getFusionSummary(),
                record.getCreatedAt()
            )).toList(),
        alertService.latest(5).stream()
            .map(alert -> new DashboardDtos.AlertCard(
                alert.getId(),
                alert.getAlertLevel(),
                alert.getMessage(),
                alert.getHandled(),
                alert.getCreatedAt()
            )).toList(),
        userRepository.findAll().stream()
            .map(user -> new DashboardDtos.UserCard(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getRole().getName(),
                user.getEnabled()
            )).toList()
    );
  }
}
