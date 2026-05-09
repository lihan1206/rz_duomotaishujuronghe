package com.example.multimodalmonitor.repository;

import com.example.multimodalmonitor.entity.AuditLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {}
