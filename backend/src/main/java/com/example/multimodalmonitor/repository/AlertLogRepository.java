package com.example.multimodalmonitor.repository;

import com.example.multimodalmonitor.entity.AlertLogEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertLogRepository extends JpaRepository<AlertLogEntity, Long> {
  long countByHandledFalse();
  List<AlertLogEntity> findTop5ByOrderByCreatedAtDesc();
}
