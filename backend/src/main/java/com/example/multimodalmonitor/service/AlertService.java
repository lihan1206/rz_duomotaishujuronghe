package com.example.multimodalmonitor.service;

import com.example.multimodalmonitor.common.AppException;
import com.example.multimodalmonitor.entity.AlertLogEntity;
import com.example.multimodalmonitor.repository.AlertLogRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlertService {
  private final AlertLogRepository alertLogRepository;
  private final AuditService auditService;

  public AlertService(AlertLogRepository alertLogRepository, AuditService auditService) {
    this.alertLogRepository = alertLogRepository;
    this.auditService = auditService;
  }

  public void createAlert(Long recordId, String alertLevel, String message, String username) {
    AlertLogEntity alert = new AlertLogEntity();
    alert.setRecordId(recordId);
    alert.setAlertLevel(alertLevel);
    alert.setMessage(message);
    alertLogRepository.save(alert);
    auditService.save(username, "告警生成", "alert_log", String.valueOf(recordId), message);
  }

  @Transactional
  public void handle(Long id, String username) {
    AlertLogEntity alert = alertLogRepository.findById(id).orElseThrow(() -> new AppException("告警不存在"));
    alert.setHandled(true);
    alert.setHandledAt(LocalDateTime.now());
    alertLogRepository.save(alert);
    auditService.save(username, "告警处理", "alert_log", String.valueOf(id), "标记为已处理");
  }

  public List<AlertLogEntity> latest(int size) {
    return alertLogRepository.findTop5ByOrderByCreatedAtDesc();
  }

  public long unhandledCount() {
    return alertLogRepository.countByHandledFalse();
  }

  public List<AlertLogEntity> all() {
    return alertLogRepository.findAll();
  }
}
