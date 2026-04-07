package com.orionbus.service.routeinfo;

import com.orionbus.library.log.verify.spring.v3.http.EnableHttpLogs;
import com.orionbus.library.tracing.verify.spring.EnableTracing;
import com.orionbus.service.routeinfo.client.toggleflag.config.FeatureFlagConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@EnableTracing
@EnableHttpLogs
@Import({FeatureFlagConfig.class})
@SpringBootApplication
public class RouteDetailsServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(RouteDetailsServiceApplication.class, args);
  }
}
