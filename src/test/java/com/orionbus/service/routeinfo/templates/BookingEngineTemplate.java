package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.client.journeys.BookingEngine;

public class BookingEngineTemplate implements TemplateLoader {

  @Override
  public void load() {

    Fixture.of(BookingEngine.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("id", random(1L, 2L));
                add("name", random("J3", "J3-WhiteLabel", "J3-Guanabara"));
                add("active", random(true, false));
                add(
                    "serviceName",
                    random(
                        "booking_engine_nova",
                        "booking_engine_nova_whitelabel",
                        "booking_engine_nova_guanabara"));
              }
            });
  }
}
