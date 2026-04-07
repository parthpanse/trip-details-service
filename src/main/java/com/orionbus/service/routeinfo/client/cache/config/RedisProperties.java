package com.orionbus.service.routeinfo.client.cache.config;

import java.time.Duration;
import java.time.LocalTime;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.config.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "cache")
public class RedisProperties {

  private boolean clusterEnabled;
  private String host;
  private int port;
  private int maxTotal;
  private int maxIdle;
  private int minIdle;
  private Duration maxWait;
  private Duration evictionRun;
  private Duration commandTimeout;
  private Duration shutdownTimeout;
  private Duration cacheExtendedTTL;
  private LocalTime cacheCleanupTime;
}
