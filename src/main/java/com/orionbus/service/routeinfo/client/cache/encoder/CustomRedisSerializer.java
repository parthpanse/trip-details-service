package com.orionbus.service.routeinfo.client.cache.encoder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.data.cache.encoder.RedisSerializer;
import org.springframework.data.cache.encoder.SerializationException;

public class CustomRedisSerializer<T> implements RedisSerializer<T> {

  private final Class<T> type;
  private final Gson gson;

  public CustomRedisSerializer(Class<T> type) {
    this.type = type;
    this.gson =
        new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .create();
  }

  @Override
  public byte[] serialize(T t) throws SerializationException {
    try {
      if (t == null) throw new SerializationException("Cannot serialize null object");
      return gson.toJson(t).getBytes();
    } catch (Exception ex) {
      throw new SerializationException("Could not serialize", ex);
    }
  }

  @Override
  public T deserialize(byte[] bytes) throws SerializationException {
    try {
      var json = new String(bytes);
      return gson.fromJson(json, type);
    } catch (Exception ex) {
      return null;
    }
  }

  public static class LocalDateTimeAdapter extends TypeAdapter<LocalDateTime> {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public void write(JsonWriter out, LocalDateTime value) throws IOException {
      out.value(value.format(formatter));
    }

    @Override
    public LocalDateTime read(JsonReader in) throws IOException {
      return LocalDateTime.parse(in.nextString(), formatter);
    }
  }

  public static class LocalDateAdapter extends TypeAdapter<LocalDate> {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;

    @Override
    public void write(JsonWriter out, LocalDate value) throws IOException {
      out.value(value.format(formatter));
    }

    @Override
    public LocalDate read(JsonReader in) throws IOException {
      return LocalDate.parse(in.nextString(), formatter);
    }
  }
}
