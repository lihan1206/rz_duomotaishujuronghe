package com.example.multimodalmonitor.service;

import com.example.multimodalmonitor.common.AppException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {
  private final Path uploadDir;

  public FileStorageService(@Value("${app.upload-dir}") String uploadDir) {
    this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    try {
      Files.createDirectories(this.uploadDir);
    } catch (IOException e) {
      throw new AppException("初始化上传目录失败");
    }
  }

  public StoredFile store(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      return null;
    }
    String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "文件" : file.getOriginalFilename());
    String suffix = "";
    int index = originalName.lastIndexOf('.');
    if (index >= 0) {
      suffix = originalName.substring(index);
    }
    String storedName = UUID.randomUUID() + suffix;
    Path target = uploadDir.resolve(storedName);
    try {
      Files.copy(file.getInputStream(), target);
    } catch (IOException e) {
      throw new AppException("文件保存失败");
    }
    return new StoredFile(originalName, "/uploads/" + storedName, target.toString());
  }

  public record StoredFile(String originalName, String fileUrl, String filePath) {}
}
