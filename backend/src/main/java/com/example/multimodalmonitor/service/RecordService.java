package com.example.multimodalmonitor.service;

import com.example.multimodalmonitor.common.AppException;
import com.example.multimodalmonitor.common.PageResult;
import com.example.multimodalmonitor.dto.RecordDtos;
import com.example.multimodalmonitor.entity.DataRecordEntity;
import com.example.multimodalmonitor.repository.DataRecordRepository;
import com.example.multimodalmonitor.security.SecurityUtils;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.criteria.Predicate;

@Service
public class RecordService {
  private final DataRecordRepository dataRecordRepository;
  private final FusionService fusionService;
  private final FileStorageService fileStorageService;
  private final AlertService alertService;
  private final AuditService auditService;

  public RecordService(
      DataRecordRepository dataRecordRepository,
      FusionService fusionService,
      FileStorageService fileStorageService,
      AlertService alertService,
      AuditService auditService
  ) {
    this.dataRecordRepository = dataRecordRepository;
    this.fusionService = fusionService;
    this.fileStorageService = fileStorageService;
    this.alertService = alertService;
    this.auditService = auditService;
  }

  public PageResult<RecordDtos.RecordView> page(int page, int size, String dataType, String riskLevel, String keyword) {
    Specification<DataRecordEntity> specification = (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();
      if (StringUtils.hasText(dataType)) {
        predicates.add(cb.equal(root.get("dataType"), dataType));
      }
      if (StringUtils.hasText(riskLevel)) {
        predicates.add(cb.equal(root.get("riskLevel"), riskLevel));
      }
      if (StringUtils.hasText(keyword)) {
        String like = "%" + keyword.trim() + "%";
        predicates.add(cb.or(
            cb.like(root.get("sourceName"), like),
            cb.like(root.get("textContent"), like),
            cb.like(root.get("fusionSummary"), like)
        ));
      }
      return cb.and(predicates.toArray(new Predicate[0]));
    };

    var result = dataRecordRepository.findAll(specification, PageRequest.of(Math.max(page - 1, 0), size, Sort.by(Sort.Direction.DESC, "createdAt")));
    return new PageResult<>(
        result.getContent().stream().map(this::toView).toList(),
        result.getTotalElements(),
        page,
        size
    );
  }

  public RecordDtos.RecordView get(Long id) {
    return toView(dataRecordRepository.findById(id).orElseThrow(() -> new AppException("数据记录不存在")));
  }

  @Transactional
  public RecordDtos.RecordView create(RecordDtos.CreateRecordRequest request, MultipartFile file) {
    var stored = fileStorageService.store(file);
    FusionService.FusionResult result = fusionService.evaluate(
        request.dataType(),
        request.textContent(),
        request.sensorTemperature(),
        request.sensorHumidity(),
        request.sensorLight(),
        stored == null ? null : stored.originalName()
    );

    DataRecordEntity entity = new DataRecordEntity();
    entity.setDataType(request.dataType());
    entity.setSourceName(request.sourceName());
    entity.setTextContent(request.textContent());
    entity.setSensorTemperature(request.sensorTemperature());
    entity.setSensorHumidity(request.sensorHumidity());
    entity.setSensorLight(request.sensorLight());
    entity.setFileName(stored == null ? null : stored.originalName());
    entity.setFilePath(stored == null ? null : stored.fileUrl());
    entity.setFusionSummary(result.summary());
    entity.setRiskLevel(result.riskLevel());
    entity.setStatus("已入库");
    entity.setCreatedBy(SecurityUtils.currentUsername().orElse("系统"));
    DataRecordEntity saved = dataRecordRepository.save(entity);

    if (!"低风险".equals(result.riskLevel())) {
      alertService.createAlert(saved.getId(), result.alertLevel(), result.summary(), SecurityUtils.currentUsername().orElse("系统"));
    }
    auditService.save(SecurityUtils.currentUsername().orElse("系统"), "新增记录", "data_record", String.valueOf(saved.getId()), saved.getFusionSummary());
    return toView(saved);
  }

  @Transactional
  public void delete(Long id) {
    DataRecordEntity entity = dataRecordRepository.findById(id).orElseThrow(() -> new AppException("数据记录不存在"));
    dataRecordRepository.delete(entity);
    auditService.save(SecurityUtils.currentUsername().orElse("系统"), "删除记录", "data_record", String.valueOf(id), entity.getSourceName());
  }

  private RecordDtos.RecordView toView(DataRecordEntity record) {
    return new RecordDtos.RecordView(
        record.getId(),
        record.getDataType(),
        record.getSourceName(),
        record.getFileName(),
        record.getFilePath(),
        record.getTextContent(),
        record.getSensorTemperature(),
        record.getSensorHumidity(),
        record.getSensorLight(),
        record.getFusionSummary(),
        record.getRiskLevel(),
        record.getStatus(),
        record.getCreatedBy(),
        record.getCreatedAt()
    );
  }
}
