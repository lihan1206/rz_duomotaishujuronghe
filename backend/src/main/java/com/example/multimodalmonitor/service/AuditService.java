package com.example.multimodalmonitor.service;

import com.example.multimodalmonitor.entity.AuditLogEntity;
import com.example.multimodalmonitor.repository.AuditLogRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
  private final AuditLogRepository auditLogRepository;

  public AuditService(AuditLogRepository auditLogRepository) {
    this.auditLogRepository = auditLogRepository;
  }

  public void save(String username, String actionType, String targetType, String targetId, String detail) {
    AuditLogEntity entity = new AuditLogEntity();
    entity.setUsername(username);
    entity.setActionType(actionType);
    entity.setTargetType(targetType);
    entity.setTargetId(targetId);
    entity.setDetail(detail);
    auditLogRepository.save(entity);
  }

  public List<AuditLogEntity> latest(int size) {
    return auditLogRepository.findAll(PageRequest.of(0, size)).getContent();
  }

  public List<AuditLogEntity> all() {
    return auditLogRepository.findAll();
  }
}
