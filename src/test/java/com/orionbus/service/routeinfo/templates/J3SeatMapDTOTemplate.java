package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.J3SeatMapDTO;
import com.orionbus.service.routeinfo.payload.J3SeatPositionDTO;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

public class J3SeatMapDTOTemplate implements TemplateLoader {

  @Override
  public void load() {

    Fixture.of(J3SeatMapDTO.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("label", random("asd-f3214-fqf443-few43", "1sd-23214-3qf443-4ew43"));
                add(
                    "prices",
                    random(
                        Map.of("price1", new BigDecimal("110.50")),
                        Map.of("price2", new BigDecimal("10.50"))));
                add("available", random(true, false));
                add("discounts", random(Set.of("ELDERLY"), Set.of("STUDENT")));
                add("position", one(J3SeatPositionDTO.class, "valid"));
                add("type", random("ELDERLY", "STUDENT"));
                add("seatType", random("comum", "leito"));
                add("features", random(Map.of("k1", "value 1"), Map.of("k2", "value 2")));
                add("meta", random(Map.of("k1", "value 1"), Map.of("k2", "value 2")));
              }
            });
  }
}
