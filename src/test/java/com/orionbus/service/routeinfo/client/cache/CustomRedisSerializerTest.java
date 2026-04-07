package com.orionbus.service.routeinfo.client.cache;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.loader.FixtureFactoryLoader;
import com.orionbus.service.routeinfo.client.cache.encoder.CustomRedisSerializer;
import com.orionbus.service.routeinfo.payload.J3RouteDetailsDTO;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.cache.encoder.SerializationException;

class CustomRedisSerializerTest {

  private CustomRedisSerializer<J3RouteDetailsDTO> encoder;
  private CustomRedisSerializer.LocalDateAdapter adapter;
  private Gson gson;
  private J3RouteDetailsDTO novaRouteDetailsDTO;

  @BeforeEach
  void setUp() {
    encoder = new CustomRedisSerializer<>(J3RouteDetailsDTO.class);
    adapter = new CustomRedisSerializer.LocalDateAdapter();
    FixtureFactoryLoader.loadTemplates("com.orionbus.service.routeinfo.templates");
    novaRouteDetailsDTO = Fixture.from(J3RouteDetailsDTO.class).gimme("valid");
    gson =
        new GsonBuilder()
            .registerTypeAdapter(
                LocalDateTime.class, new CustomRedisSerializer.LocalDateTimeAdapter())
            .registerTypeAdapter(LocalDate.class, new CustomRedisSerializer.LocalDateAdapter())
            .create();
  }

  @Test
  void shouldSerializeObjectToByteArray() {
    byte[] result = encoder.serialize(novaRouteDetailsDTO);
    assertNotNull(result, "Serialized byte array should not be null");
    assertEquals(
        gson.toJson(novaRouteDetailsDTO),
        new String(result),
        "Serialized output should match the expected JSON");
  }

  @Test
  void testDeserializeInvalidData() {
    CustomRedisSerializer<J3RouteDetailsDTO> encoder =
        new CustomRedisSerializer<>(J3RouteDetailsDTO.class);

    try {
      byte[] invalidData = "invalid data".getBytes();
      encoder.deserialize(invalidData);
    } catch (Exception e) {
      Assertions.assertTrue(e instanceof IllegalArgumentException);
    }
  }

  @Test
  void shouldDeserializeByteArrayToObject() {
    byte[] bytes = gson.toJson(novaRouteDetailsDTO).getBytes();
    J3RouteDetailsDTO result = encoder.deserialize(bytes);
    assertNotNull(result, "Deserialized object should not be null");
    assertEquals(novaRouteDetailsDTO.getUuid(), result.getUuid());
  }

  @Test
  void shouldReturnNullWhenDeserializationFails() {
    byte[] bytes = "invalid json".getBytes();
    assertNull(
        encoder.deserialize(bytes), "Deserialization should return null for invalid input");
  }

  @Test
  void shouldThrowSerializationExceptionWhenSerializingNull() {
    assertThrows(
        SerializationException.class,
        () -> encoder.serialize(null),
        "SerializationException should be thrown for null object");
  }

  @Test
  void writeShouldThrowExceptionWhenDateIsNull() {
    JsonWriter jsonWriter = new JsonWriter(new StringWriter());
    assertThrows(NullPointerException.class, () -> adapter.write(jsonWriter, null));
  }

  @Test
  void shouldWriteDate() throws IOException {
    var stringWriter = new StringWriter();
    var jsonWriter = new JsonWriter(stringWriter);
    var spyAdapter = spy(adapter);
    var date = LocalDate.now();
    spyAdapter.write(jsonWriter, date);
    verify(spyAdapter).write(jsonWriter, date);
    assertTrue(stringWriter.toString().contains(date.toString()));
  }

  @Test
  void shouldReadDate() throws IOException {
    var date = LocalDate.now();
    JsonReader jsonReader = new JsonReader(new StringReader(new Gson().toJson(date.toString())));
    var spyAdapter = spy(adapter);
    LocalDate result = spyAdapter.read(jsonReader);
    verify(spyAdapter).read(jsonReader);
    assertEquals(date, result);
  }

  @Test
  void readShouldThrowExceptionWhenDateIsInvalid() {
    assertThrows(
        Exception.class,
        () -> {
          String json = "\"invalid-date\"";
          JsonReader jsonReader = new JsonReader(new StringReader(json));
          adapter.read(jsonReader);
        });
  }
}
