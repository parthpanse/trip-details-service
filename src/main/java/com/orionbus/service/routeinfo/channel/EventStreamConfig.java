package com.orionbus.service.routeinfo.channel;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventStreamConfig {
  private final String environmentName;

  public EventStreamConfig(@Value("${env.name}") String environmentName) {
    this.environmentName = environmentName;
  }

  public String getEnvironmentName() {
    return this.environmentName.toUpperCase();
  }

  public String getEventSourceName() {
    return "ROUTE_DETAILS_SERVICE_" + getEnvironmentName();
  }

  public String getEventItineraryScreenshotName() {
    return "ROUTE_DETAILS_ITINERARY_SCREENSHOT_" + getEnvironmentName();
  }

  public Boolean isLive() {
    return getEnvironmentName().contains("LIVE");
  }
}
