package com.orionbus.service.routeinfo.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import io.com.six2six.fixturefactory.loader.FixtureFactoryLoader;
import com.orionbus.service.routeinfo.controller.inbound.RouteItineraryRequest;
import com.orionbus.service.routeinfo.controller.outbound.schedule.RouteItineraryResponse;
import com.orionbus.service.routeinfo.channel.EventStreamConfig;
import com.orionbus.service.routeinfo.channel.EventStreamItineraryScreenshot;
import com.orionbus.service.routeinfo.channel.TopicNotificationRequest;
import com.orionbus.service.routeinfo.channel.TopicService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.lang.reflect.Field;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RouteItineraryEventStreamServiceTest {

  @Mock private EventStreamConfig eventStreamConfig;

  @Mock private TopicService channelService;

  @Mock private ObjectMapper objectMapper;

  @InjectMocks private RouteItineraryEventStreamService scheduleEventStreamService;

  private EventStreamItineraryScreenshot event;

  @BeforeAll
  static void setup() {
    FixtureFactoryLoader.loadTemplates("com.orionbus.service.routeinfo.templates");
  }

  @BeforeEach
  void setUp() throws Exception {
    RouteItineraryRequest routeItineraryRequest =
        new RouteItineraryRequest(
            "6763",
            "152",
            "3116",
            "2025-06-06",
            "RIODC",
            "booking_engine_nova",
            null,
            "sao-paulo-sp",
            "Sao Paulo - SP",
            "rio-de-janeiro-rj",
            "Rio de Janeiro - RJ",
            "2");
    event =
        EventStreamItineraryScreenshot.builder()
            .inbound(List.of(routeItineraryRequest))
            .outbound(List.of(RouteItineraryResponse.builder().build()))
            .build();

    Field channelArnField = scheduleEventStreamService.getClass().getDeclaredField("channelArn");
    channelArnField.setAccessible(true);
    channelArnField.set(scheduleEventStreamService, "arn:aws:sns:channel");
  }

  @Test
  void shouldSendEventSuccessfully() throws Exception {
    String eventJson = "{}";
    Mockito.when(objectMapper.writeValueAsString(event)).thenReturn(eventJson);
    Mockito.when(eventStreamConfig.getEventItineraryScreenshotName()).thenReturn("SOURCE");
    Mockito.when(eventStreamConfig.isLive()).thenReturn(false);

    scheduleEventStreamService.send(event);

    verify(channelService)
        .notify(any(TopicNotificationRequest.class), Mockito.eq("arn:aws:sns:channel"));
  }

  @Test
  void shouldNotThrowWhenJsonConversionFails() throws Exception {
    Mockito.when(objectMapper.writeValueAsString(event))
        .thenThrow(new RuntimeException("JSON error"));

    assertDoesNotThrow(() -> scheduleEventStreamService.send(event));

    verifyNoInteractions(channelService);
  }
}
