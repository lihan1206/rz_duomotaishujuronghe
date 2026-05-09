package com.example.multimodalmonitor.controller;

import com.example.multimodalmonitor.common.ApiResponse;
import com.example.multimodalmonitor.common.PageResult;
import com.example.multimodalmonitor.dto.RecordDtos;
import com.example.multimodalmonitor.service.RecordService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/data-records")
public class DataRecordController {
  private final RecordService recordService;

  public DataRecordController(RecordService recordService) {
    this.recordService = recordService;
  }

  @GetMapping
  public ApiResponse<PageResult<RecordDtos.RecordView>> page(
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) String dataType,
      @RequestParam(required = false) String riskLevel,
      @RequestParam(required = false) String keyword) {
    return ApiResponse.success(recordService.page(page, size, dataType, riskLevel, keyword));
  }

  @GetMapping("/{id}")
  public ApiResponse<RecordDtos.RecordView> detail(@PathVariable Long id) {
    return ApiResponse.success(recordService.get(id));
  }

  @PostMapping
  public ApiResponse<RecordDtos.RecordView> create(@Valid @ModelAttribute RecordDtos.CreateRecordRequest request,
                                                   @RequestParam(required = false) MultipartFile file) {
    return ApiResponse.success("新增成功", recordService.create(request, file));
  }

  @DeleteMapping("/{id}")
  public ApiResponse<Void> delete(@PathVariable Long id) {
    recordService.delete(id);
    return ApiResponse.success("删除成功", null);
  }
}
