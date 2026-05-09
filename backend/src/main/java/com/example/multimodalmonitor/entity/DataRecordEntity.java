package com.example.multimodalmonitor.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "data_record")
public class DataRecordEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 32)
  private String dataType;

  @Column(nullable = false, length = 128)
  private String sourceName;

  @Column(length = 255)
  private String fileName;

  @Column(length = 512)
  private String filePath;

  @Column(columnDefinition = "TEXT")
  private String textContent;

  private BigDecimal sensorTemperature;
  private BigDecimal sensorHumidity;
  private BigDecimal sensorLight;

  @Column(nullable = false, length = 512)
  private String fusionSummary;

  @Column(nullable = false, length = 16)
  private String riskLevel;

  @Column(nullable = false, length = 32)
  private String status;

  @Column(length = 64)
  private String createdBy;

  @CreationTimestamp
  private LocalDateTime createdAt;

  @UpdateTimestamp
  private LocalDateTime updatedAt;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getDataType() {
    return dataType;
  }

  public void setDataType(String dataType) {
    this.dataType = dataType;
  }

  public String getSourceName() {
    return sourceName;
  }

  public void setSourceName(String sourceName) {
    this.sourceName = sourceName;
  }

  public String getFileName() {
    return fileName;
  }

  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

  public String getFilePath() {
    return filePath;
  }

  public void setFilePath(String filePath) {
    this.filePath = filePath;
  }

  public String getTextContent() {
    return textContent;
  }

  public void setTextContent(String textContent) {
    this.textContent = textContent;
  }

  public BigDecimal getSensorTemperature() {
    return sensorTemperature;
  }

  public void setSensorTemperature(BigDecimal sensorTemperature) {
    this.sensorTemperature = sensorTemperature;
  }

  public BigDecimal getSensorHumidity() {
    return sensorHumidity;
  }

  public void setSensorHumidity(BigDecimal sensorHumidity) {
    this.sensorHumidity = sensorHumidity;
  }

  public BigDecimal getSensorLight() {
    return sensorLight;
  }

  public void setSensorLight(BigDecimal sensorLight) {
    this.sensorLight = sensorLight;
  }

  public String getFusionSummary() {
    return fusionSummary;
  }

  public void setFusionSummary(String fusionSummary) {
    this.fusionSummary = fusionSummary;
  }

  public String getRiskLevel() {
    return riskLevel;
  }

  public void setRiskLevel(String riskLevel) {
    this.riskLevel = riskLevel;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public String getCreatedBy() {
    return createdBy;
  }

  public void setCreatedBy(String createdBy) {
    this.createdBy = createdBy;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }
}
