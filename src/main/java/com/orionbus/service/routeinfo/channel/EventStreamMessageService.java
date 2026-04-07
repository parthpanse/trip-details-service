package com.orionbus.service.routeinfo.channel;

import static java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.UUID;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;

@Service
public class EventStreamMessageService {
  private final EventStreamConfig eventStreamConfig;
  private final ObjectMapper objectMapper;

  public EventStreamMessageService(EventStreamConfig eventStreamConfig, ObjectMapper objectMapper) {
    this.eventStreamConfig = eventStreamConfig;
    this.objectMapper = objectMapper;
  }

  public <T> EventStreamMessage createEventStreamMessage(T data)
      throws EventStreamMessageServiceException {
    try {
      var dataAsString = convertDataToString(data);
      var signature = generateSignature(dataAsString);

      return createTopicMessage(dataAsString, signature);
    } catch (Exception fault) {
      throw new EventStreamMessageServiceException(
          "Error while trying to post the message", fault);
    }
  }

  private <T> String convertDataToString(T data) throws JsonProcessingException {
    return objectMapper.writeValueAsString(data);
  }

  private String generateSignature(String data) {
    return DigestUtils.sha256Hex(data);
  }

  private EventStreamMessage createTopicMessage(String data, String signature) {
    return new EventStreamMessage.Builder()
        .id(UUID.randomUUID().toString())
        .data(data)
        .signingTimestamp(getCurrentDateTime())
        .signature(signature)
        .prod(eventStreamConfig.isLive())
        .eventSource(eventStreamConfig.getEventSourceName())
        .timestamp(getCurrentDateTime())
        .build();
  }

  private String getCurrentDateTime() {
    return LocalDateTime.now().format(ISO_LOCAL_DATE_TIME);
  }
}
