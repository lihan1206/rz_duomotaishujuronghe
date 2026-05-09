package com.example.multimodalmonitor.repository;

import com.example.multimodalmonitor.entity.DataRecordEntity;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DataRecordRepository extends JpaRepository<DataRecordEntity, Long>, JpaSpecificationExecutor<DataRecordEntity> {
  long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
  List<DataRecordEntity> findTop5ByOrderByCreatedAtDesc();
}
