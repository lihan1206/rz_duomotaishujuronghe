package com.example.multimodalmonitor.controller;

import com.example.multimodalmonitor.common.ApiResponse;
import com.example.multimodalmonitor.dto.AuditDtos;
import com.example.multimodalmonitor.service.AuditService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audits")
public class AuditController {
  private final AuditService auditService;

  public AuditController(AuditService auditService) {
    this.auditService = auditService;
  }

  @GetMapping
  public ApiResponse<List<AuditDtos.AuditView>> list() {
    return ApiResponse.success(auditService.all().stream().map(log -> new AuditDtos.AuditView(
        log.getId(),
        log.getUsername(),
        log.getActionType(),
        log.getTargetType(),
        log.getTargetId(),
        log.getDetail(),
        log.getCreatedAt()
    )).toList());
  }
}
