package com.orionbus.service.routeinfo.channel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EventStreamConfigTest {

  @Test
  void shouldReturnUpperCaseEnvironmentName() {
    EventStreamConfig config = new EventStreamConfig("canary");
    assertEquals("STG", config.getEnvironmentName());
  }

  @Test
  void shouldReturnCorrectEventSourceName() {
    EventStreamConfig config = new EventStreamConfig("canary");
    assertEquals("ROUTE_DETAILS_SERVICE_STG", config.getEventSourceName());
  }

  @Test
  void shouldReturnCorrectItineraryScreenshotName() {
    EventStreamConfig config = new EventStreamConfig("canary");
    assertEquals("ROUTE_DETAILS_ITINERARY_SCREENSHOT_STG", config.getEventItineraryScreenshotName());
  }

  @Test
  void shouldReturnTrueWhenEnvironmentIsLive() {
    EventStreamConfig config = new EventStreamConfig("prod");
    assertTrue(config.isLive());
  }
}
