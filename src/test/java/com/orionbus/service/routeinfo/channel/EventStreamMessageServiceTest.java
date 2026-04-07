package com.orionbus.service.routeinfo.channel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventStreamMessageServiceTest {
  private final String DATA = "testData";
  private EventStreamMessageService eventStreamMessageService;
  private EventStreamConfig eventStreamConfig;
  @Mock private ObjectMapper objectMapper;

  @BeforeEach
  void setup() {
    eventStreamConfig = new EventStreamConfig("prod");
    eventStreamMessageService = new EventStreamMessageService(eventStreamConfig, objectMapper);
  }

  @Test
  void itShouldCreateEventStreamMessageSuccess() throws JsonProcessingException {
    when(objectMapper.writeValueAsString(DATA)).thenReturn(DATA);

    EventStreamMessage eventStreamMessage =
        eventStreamMessageService.createEventStreamMessage(DATA);

    assertNotNull(eventStreamMessage);
    assertEquals(DATA, eventStreamMessage.data());
    assertNotNull(eventStreamMessage.id());
    assertNotNull(eventStreamMessage.signature());
    assertNotNull(eventStreamMessage.signingTimestamp());
    assertTrue(eventStreamMessage.prod());
    assertEquals(eventStreamConfig.getEventSourceName(), eventStreamMessage.eventSource());
    assertNotNull(eventStreamMessage.timestamp());
  }

  @Test
  void itShouldThrowsExceptionWhenTryToCreateEventStreamMessage() throws JsonProcessingException {
    when(objectMapper.writeValueAsString(DATA)).thenThrow(JsonProcessingException.class);
    assertThrows(
        EventStreamMessageServiceException.class,
        () -> eventStreamMessageService.createEventStreamMessage(DATA));
  }
}
