package com.example.multimodalmonitor.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {
  private final Jwt jwt = new Jwt();
  private String uploadDir;

  public Jwt getJwt() {
    return jwt;
  }

  public String getUploadDir() {
    return uploadDir;
  }

  public void setUploadDir(String uploadDir) {
    this.uploadDir = uploadDir;
  }

  public static class Jwt {
    private String secret;
    private long expirationHours = 24;

    public String getSecret() {
      return secret;
    }

    public void setSecret(String secret) {
      this.secret = secret;
    }

    public long getExpirationHours() {
      return expirationHours;
    }

    public void setExpirationHours(long expirationHours) {
      this.expirationHours = expirationHours;
    }
  }
}
