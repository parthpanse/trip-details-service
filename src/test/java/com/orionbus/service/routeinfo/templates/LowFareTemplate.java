package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.client.journeys.LowFare;
import java.math.BigDecimal;

public class LowFareTemplate implements TemplateLoader {

  @Override
  public void load() {

    Fixture.of(LowFare.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("active", random(false, true));
                add("availableSeats", random(1, 2, 3, 4, 5, 6, 7, 8, 9, 10));
                add("price", random(new BigDecimal("100"), new BigDecimal("110")));
              }
            });
  }
}
