package com.example.multimodalmonitor.service;

import com.example.multimodalmonitor.entity.AlertLogEntity;
import com.example.multimodalmonitor.entity.DataRecordEntity;
import com.example.multimodalmonitor.entity.RoleEntity;
import com.example.multimodalmonitor.entity.UserEntity;
import com.example.multimodalmonitor.repository.AlertLogRepository;
import com.example.multimodalmonitor.repository.DataRecordRepository;
import com.example.multimodalmonitor.repository.RoleRepository;
import com.example.multimodalmonitor.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SeedService implements ApplicationRunner {
  private final RoleRepository roleRepository;
  private final UserRepository userRepository;
  private final DataRecordRepository dataRecordRepository;
  private final AlertLogRepository alertLogRepository;
  private final PasswordEncoder passwordEncoder;
  private final FusionService fusionService;

  public SeedService(
      RoleRepository roleRepository,
      UserRepository userRepository,
      DataRecordRepository dataRecordRepository,
      AlertLogRepository alertLogRepository,
      PasswordEncoder passwordEncoder,
      FusionService fusionService
  ) {
    this.roleRepository = roleRepository;
    this.userRepository = userRepository;
    this.dataRecordRepository = dataRecordRepository;
    this.alertLogRepository = alertLogRepository;
    this.passwordEncoder = passwordEncoder;
    this.fusionService = fusionService;
  }

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    RoleEntity adminRole = roleRepository.findByName("ADMIN").orElseGet(() -> saveRole("ADMIN", "系统管理员"));
    RoleEntity operatorRole = roleRepository.findByName("OPERATOR").orElseGet(() -> saveRole("OPERATOR", "运营人员"));

    if (userRepository.findByUsername("admin").isEmpty()) {
      UserEntity admin = new UserEntity();
      admin.setUsername("admin");
      admin.setPasswordHash(passwordEncoder.encode("Admin@123456"));
      admin.setNickname("系统管理员");
      admin.setRole(adminRole);
      admin.setEnabled(true);
      userRepository.save(admin);
    }
    if (userRepository.findByUsername("operator").isEmpty()) {
      UserEntity operator = new UserEntity();
      operator.setUsername("operator");
      operator.setPasswordHash(passwordEncoder.encode("Operator@123456"));
      operator.setNickname("运营专员");
      operator.setRole(operatorRole);
      operator.setEnabled(true);
      userRepository.save(operator);
    }

    if (dataRecordRepository.count() == 0) {
      List<DataRecordEntity> seeds = buildSeedRecords();
      dataRecordRepository.saveAll(seeds);
      for (DataRecordEntity record : seeds) {
        if (!"低风险".equals(record.getRiskLevel())) {
          AlertLogEntity alert = new AlertLogEntity();
          alert.setRecordId(record.getId());
          alert.setAlertLevel("高风险".equals(record.getRiskLevel()) ? "严重" : "一般");
          alert.setMessage(record.getFusionSummary());
          alert.setHandled(false);
          alertLogRepository.save(alert);
        }
      }
    }
  }

  private RoleEntity saveRole(String name, String description) {
    RoleEntity role = new RoleEntity();
    role.setName(name);
    role.setDescription(description);
    return roleRepository.save(role);
  }

  private List<DataRecordEntity> buildSeedRecords() {
    DataRecordEntity a = buildRecord("sensor", "机房温湿度传感器", null,
        new BigDecimal("42.3"), new BigDecimal("63.4"), new BigDecimal("18.0"), "系统巡检");
    DataRecordEntity b = buildRecord("text", "人工巡检文本", "巡检人员反馈：3号机柜存在烟味，建议立即复核。",
        null, null, null, "值班员");
    DataRecordEntity c = buildRecord("mixed", "门禁与环境联动", "门禁记录正常，温度略有上升。",
        new BigDecimal("37.2"), new BigDecimal("58.2"), new BigDecimal("42.0"), "融合平台");
    return List.of(a, b, c);
  }

  private DataRecordEntity buildRecord(String dataType, String sourceName, String textContent, BigDecimal temperature, BigDecimal humidity, BigDecimal light, String createdBy) {
    FusionService.FusionResult result = fusionService.evaluate(dataType, textContent, temperature, humidity, light, null);
    DataRecordEntity record = new DataRecordEntity();
    record.setDataType(dataType);
    record.setSourceName(sourceName);
    record.setTextContent(textContent);
    record.setSensorTemperature(temperature);
    record.setSensorHumidity(humidity);
    record.setSensorLight(light);
    record.setFusionSummary(result.summary());
    record.setRiskLevel(result.riskLevel());
    record.setStatus("已入库");
    record.setCreatedBy(createdBy);
    return record;
  }
}
