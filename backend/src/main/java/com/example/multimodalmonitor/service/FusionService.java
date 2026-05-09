package com.example.multimodalmonitor.service;

import com.example.multimodalmonitor.entity.DataRecordEntity;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class FusionService {

  public FusionResult evaluate(String dataType, String textContent, BigDecimal temperature, BigDecimal humidity, BigDecimal light, String fileName) {
    List<String> reasons = new ArrayList<>();
    String riskLevel = "低风险";

    if ("sensor".equalsIgnoreCase(dataType)) {
      if (temperature != null && temperature.compareTo(BigDecimal.valueOf(40)) >= 0) {
        reasons.add("温度偏高");
        riskLevel = "高风险";
      } else if (temperature != null && temperature.compareTo(BigDecimal.valueOf(35)) >= 0) {
        reasons.add("温度升高");
        riskLevel = "中风险";
      }
      if (humidity != null && humidity.compareTo(BigDecimal.valueOf(85)) >= 0) {
        reasons.add("湿度偏高");
        riskLevel = "高风险";
      }
      if (light != null && light.compareTo(BigDecimal.valueOf(20)) <= 0) {
        reasons.add("光照偏低");
        if (!"高风险".equals(riskLevel)) {
          riskLevel = "中风险";
        }
      }
    }

    if ("text".equalsIgnoreCase(dataType) || StringUtils.hasText(textContent)) {
      String normalized = textContent == null ? "" : textContent;
      if (containsAny(normalized, "火", "烟", "异常", "泄漏", "入侵", "故障")) {
        reasons.add("文本识别到异常关键词");
        riskLevel = "高风险";
      } else if (containsAny(normalized, "关注", "预警", "升高", "偏高")) {
        reasons.add("文本出现预警倾向");
        if (!"高风险".equals(riskLevel)) {
          riskLevel = "中风险";
        }
      }
    }

    if ("image".equalsIgnoreCase(dataType) && StringUtils.hasText(fileName)) {
      if (containsAny(fileName, "alarm", "warning", "异常", "火", "烟")) {
        reasons.add("文件名指向告警场景");
        riskLevel = "高风险";
      }
    }

    if ("mixed".equalsIgnoreCase(dataType)) {
      if (reasons.isEmpty()) {
        reasons.add("多源数据完成基础融合");
      }
      if (temperature != null || humidity != null || StringUtils.hasText(textContent)) {
        if (temperature != null && temperature.compareTo(BigDecimal.valueOf(38)) >= 0) {
          riskLevel = "高风险";
          reasons.add("综合数据中温度偏高");
        } else if (!"高风险".equals(riskLevel)) {
          riskLevel = "中风险";
        }
      }
    }

    if (reasons.isEmpty()) {
      reasons.add("数据状态平稳");
    }

    String summary = "融合结果：" + String.join("；", reasons) + "，当前判定为" + riskLevel + "。";
    String alertLevel = "低风险".equals(riskLevel) ? "正常" : ("中风险".equals(riskLevel) ? "一般" : "严重");
    return new FusionResult(summary, riskLevel, alertLevel);
  }

  private boolean containsAny(String source, String... keywords) {
    for (String keyword : keywords) {
      if (source.contains(keyword)) {
        return true;
      }
    }
    return false;
  }

  public record FusionResult(String summary, String riskLevel, String alertLevel) {}
}
