package com.orionbus.service.routeinfo.observing;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class JsonLogSerializer {

  private static final ObjectMapper objectMapper = new ObjectMapper();

  private JsonLogSerializer() {}

  public static String serialize(Object metric) {
    try {
      return objectMapper.writeValueAsString(metric);
    } catch (JsonProcessingException e) {
      log.error("Parser json error", e);
      return null;
    }
  }
}
