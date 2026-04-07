package com.orionbus.service.routeinfo.controller.outbound.encoder;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class PriceMapSerializer extends JsonSerializer<Map<String, BigDecimal>> {

  @Override
  public void serialize(
      Map<String, BigDecimal> value, JsonGenerator gen, SerializerProvider encoders)
      throws IOException {
    Map<String, String> output = new HashMap<>();
    for (Map.Entry<String, BigDecimal> entry : value.entrySet()) {
      output.put(entry.getKey(), entry.getValue().setScale(2).toString());
    }

    gen.writeObject(output);
  }
}
