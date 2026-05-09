package com.example.multimodalmonitor.service;

import com.example.multimodalmonitor.dto.AlertDtos;
import com.example.multimodalmonitor.entity.AlertLogEntity;
import com.example.multimodalmonitor.repository.AlertLogRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AlertQueryService {
  private final AlertLogRepository alertLogRepository;

  public AlertQueryService(AlertLogRepository alertLogRepository) {
    this.alertLogRepository = alertLogRepository;
  }

  public List<AlertDtos.AlertView> all() {
    return alertLogRepository.findAll().stream().map(this::toView).toList();
  }

  public List<AlertDtos.AlertView> latest(int size) {
    return alertLogRepository.findAll(org.springframework.data.domain.PageRequest.of(0, size)).getContent().stream()
        .map(this::toView).toList();
  }

  public AlertDtos.AlertView toView(AlertLogEntity alert) {
    return new AlertDtos.AlertView(
        alert.getId(),
        alert.getRecordId(),
        alert.getAlertLevel(),
        alert.getMessage(),
        alert.getHandled(),
        alert.getHandledAt(),
        alert.getCreatedAt()
    );
  }
}
