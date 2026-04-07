package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.client.journeys.BookingEngine;
import com.orionbus.service.routeinfo.client.journeys.LowFare;
import com.orionbus.service.routeinfo.client.journeys.ServiceClass;
import com.orionbus.service.routeinfo.client.journeys.TravelCompany;
import com.orionbus.service.routeinfo.client.journeys.RoutesResponse;
import com.orionbus.service.routeinfo.controller.outbound.PlaceResponse;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public class RoutesResponseTemplate implements TemplateLoader {

  @Override
  public void load() {

    Fixture.of(RoutesResponse.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("uuid", random("asdf-qwer-qwerqr-qwer", "3241-werqwer-41243-qwerq"));
                add("originPlaceId", random(1L, 2L));
                add("destinationPlaceId", random(1L, 2L));
                add("referencePrice", random(new BigDecimal("10"), new BigDecimal("20")));
                add("originalPrice", random(new BigDecimal("110"), new BigDecimal("120")));
                add("departureDateTime", LocalDateTime.now());
                add("arrivalDateTime", LocalDateTime.now().plusDays(1));
                add("routeType", random("ONESTOP", "DIRECT"));
                add("metadata", random(Map.of("k1", "value 1"), Map.of("k2", "value 2")));
                add("travelCompany", one(TravelCompany.class, "valid"));
                add("bookingEngine", one(BookingEngine.class, "valid"));
                add("lowFare", one(LowFare.class, "valid"));
                add("serviceClass", one(ServiceClass.class, "valid"));
                add("anttServiceClass", one(ServiceClass.class, "valid"));
                add("originRemoteCode", random(1L, 2L, 3L, 4L, 5L));
                add("destinationRemoteCode", random(1L, 2L, 3L, 4L, 5L));
                add("originPlace", one(PlaceResponse.class, "valid"));
                add("destinationPlace", one(PlaceResponse.class, "valid"));
              }
            });
  }
}
