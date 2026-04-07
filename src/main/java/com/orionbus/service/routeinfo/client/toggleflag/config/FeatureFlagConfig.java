package com.orionbus.service.routeinfo.client.toggleflag.config;

import com.orionbus.feature.flag.FeatureFlag;
import com.orionbus.service.routeinfo.client.toggleflag.config.FeatureFlagProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeatureFlagConfig {

  @Bean
  public FeatureFlag getFeatureFlag(FeatureFlagProperties featureFlagProperties) {
    return new FeatureFlag(
        featureFlagProperties.getUrl(),
        featureFlagProperties.getToken(),
        featureFlagProperties.getFetchInterval(),
        false);
  }
}
