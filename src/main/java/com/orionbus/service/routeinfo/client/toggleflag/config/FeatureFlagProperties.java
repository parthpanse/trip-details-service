package com.orionbus.service.routeinfo.client.toggleflag.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.config.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "feature.flag.api")
public class FeatureFlagProperties {

  private String url;
  private String token;
  private Integer fetchInterval;
}
