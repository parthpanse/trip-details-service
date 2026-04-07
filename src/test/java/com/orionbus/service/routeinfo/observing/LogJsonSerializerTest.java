package com.orionbus.service.routeinfo.observing;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.loader.FixtureFactoryLoader;
import com.orionbus.service.routeinfo.client.nova.inbound.J3RouteDetailsRequest;
import com.orionbus.service.routeinfo.observing.entity.J3SearchMetric;
import java.util.function.Function;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class LogJsonSerializerTest {

  @BeforeAll
  static void setup() {
    FixtureFactoryLoader.loadTemplates("com.orionbus.service.routeinfo.templates");
  }

  @Test
  void shouldSerializeJ3SearchMetricToJsonSuccessfully() {
    J3RouteDetailsRequest inbound = Fixture.from(J3RouteDetailsRequest.class).gimme("valid");

    J3SearchMetric metric =
        J3SearchMetric.builder().inbound(inbound).message("J3 inbound logged").build();

    String json = JsonLogSerializer.serialize(metric);

    assertNotNull(json);
    assertTrue(json.contains("J3 inbound logged"));
    assertTrue(json.contains(inbound.getUuid()));
    assertTrue(json.contains(String.valueOf(inbound.getOrigin())));
  }

  @Test
  void shouldReturnNullWhenSerializationFails() {
    Object invalid =
        new Object() {
          @SuppressWarnings("unused")
          final Function<String, String> broken = String::toUpperCase;
        };

    String json = JsonLogSerializer.serialize(invalid);

    assertNull(json);
  }
}
