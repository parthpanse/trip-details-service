package com.orionbus.service.routeinfo.helpers;

import com.orionbus.service.routeinfo.fault.Base64DecodingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Base64JsonUtils {
  private static final ObjectMapper objectMapper = new ObjectMapper();

  public static <T> T decode(String base64, TypeReference<T> typeReference) {
    if (base64 == null || base64.isEmpty()) {
      throw new IllegalArgumentException("The Base64 JSON parameter cannot be null or empty");
    }
    if (typeReference == null) {
      throw new IllegalArgumentException("The target class cannot be null");
    }
    try {
      byte[] decodedBytes = Base64.getUrlDecoder().decode(base64);
      var json = new String(decodedBytes, StandardCharsets.UTF_8);
      return objectMapper.readValue(json, typeReference);
    } catch (Exception e) {
      throw new Base64DecodingException();
    }
  }
}
