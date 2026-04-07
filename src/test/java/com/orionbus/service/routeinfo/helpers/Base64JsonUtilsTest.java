package com.orionbus.service.routeinfo.helpers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.orionbus.service.routeinfo.controller.inbound.RouteItineraryRequest;
import com.orionbus.service.routeinfo.fault.Base64DecodingException;
import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

class Base64JsonUtilsTest {

  @Test
  void shouldReturnObjectWhenBase64IsValid() {
    String base64 =
        "eyJvcmlnaW5SZW1vdGVDb2RlIjoiNjc2MyIsImRlc3RpbmF0aW9uUmVtb3RlQ29kZSI6IjE1MiIsInNlcnZpY2UiOiIzMTE2IiwiZ3JvdXAiOiJSSU9EQyIsImJvb2tpbmdFbmdpbmUiOiJib29raW5nX2VuZ2luZV9qMyIsInRyaXBEYXRlIjoiMjAyNS0wNi0wNiJ9";

    RouteItineraryRequest payload =
        Base64JsonUtils.decode(base64, new TypeReference<RouteItineraryRequest>() {});

    assertNotNull(payload);
    assertEquals("6763", payload.originRemoteCode());
    assertEquals("152", payload.destinationRemoteCode());
    assertEquals("3116", payload.service());
    assertEquals("RIODC", payload.group());
    assertEquals("booking_engine_nova", payload.bookingEngine());
    assertEquals("2025-06-06", payload.routeDate());
  }

  @Test
  void shouldThrownExceptionWhenBase64IsNull() {
    Executable decodeCall =
        () -> Base64JsonUtils.decode(null, new TypeReference<RouteItineraryRequest>() {});
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, decodeCall);
    assertEquals("The Base64 JSON parameter cannot be null or empty", ex.getMessage());
  }

  @Test
  void shouldThrowExceptionWhenBase64IsEmpty() {
    Executable decodeCall =
        () -> Base64JsonUtils.decode("", new TypeReference<RouteItineraryRequest>() {});
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, decodeCall);
    assertEquals("The Base64 JSON parameter cannot be null or empty", ex.getMessage());
  }

  @Test
  void shouldThrowExceptionWhenClassIsNull() {
    String base64 = "eyJmb28iOiJiYXIifQ==";
    Executable decodeCall = () -> Base64JsonUtils.decode(base64, null);
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, decodeCall);
    assertEquals("The target class cannot be null", ex.getMessage());
  }

  @Test
  void shouldThrowBase64DecodingExceptionWhenBase64IsInvalid() {
    Executable decodeCall =
        () ->
            Base64JsonUtils.decode("invalid-base64", new TypeReference<RouteItineraryRequest>() {});
    Base64DecodingException ex = assertThrows(Base64DecodingException.class, decodeCall);
  }
}
