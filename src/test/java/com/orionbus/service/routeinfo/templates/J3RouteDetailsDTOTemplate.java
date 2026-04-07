package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.J3SeatMapDTO;
import com.orionbus.service.routeinfo.payload.J3RouteDetailsDTO;
import com.orionbus.service.routeinfo.payload.PlaceScheduleDTO;
import com.orionbus.service.routeinfo.payload.TravelCompanyDTO;
import java.math.BigDecimal;
import java.util.Map;

public class J3RouteDetailsDTOTemplate implements TemplateLoader {

  @Override
  public void load() {

    Fixture.of(J3RouteDetailsDTO.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("uuid", random("asd-f3214-fqf443-few43", "1sd-23214-3qf443-4ew43"));
                add("serviceClass", random("comum", "leito"));
                add("suportesReservation", random(true, false));
                add("currency", "BRL");
                add(
                    "price",
                    random(
                        Map.of("default", new BigDecimal("110.50")),
                        Map.of("default", new BigDecimal("10.50"))));
                add("map", fixture(J3SeatMapDTO.class, 3, "valid"));
                add("travelCompany", one(TravelCompanyDTO.class, "valid"));
                add("busName", random("bus1", "bus2", "bus3"));
                add(
                    "from",
                    random(
                        "sao-paulo-tiete-sp", "rio-de-janeiro-rj", "salvador-ba", "curitiba-pr"));
                add(
                    "to",
                    random(
                        "sao-paulo-tiete-sp", "rio-de-janeiro-rj", "salvador-ba", "curitiba-pr"));
                add("metadata", random(Map.of("k1", "value 1"), Map.of("k2", "value 2")));
                add("departure", one(PlaceScheduleDTO.class, "valid"));
                add("arrival", one(PlaceScheduleDTO.class, "valid"));
              }
            });
  }
}
