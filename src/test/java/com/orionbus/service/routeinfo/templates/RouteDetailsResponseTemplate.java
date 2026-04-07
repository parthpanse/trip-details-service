package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.controller.outbound.*;
import com.orionbus.service.routeinfo.controller.outbound.Discount;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RouteDetailsResponseTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(RouteDetailsResponse.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("uuid", "16f103f7-263f-3a25-929c-c9b5121567b1");
                add("currency", "BRL");
                add("price", Map.of("default", BigDecimal.valueOf(100.0)));
                add("referencePrice", Map.of("default", BigDecimal.valueOf(100.0)));
                add("originalPrice", Map.of("default", BigDecimal.valueOf(120.0)));
                add(
                    "discounts",
                    Map.of(
                        "student",
                        new Discount(
                            BigDecimal.valueOf(80),
                            20.0,
                            "student",
                            1,
                            false,
                            true,
                            false,
                            "Authority",
                            60,
                            10,
                            2,
                            1,
                            true,
                            new Requirements(
                                true, false, true, true, false, true, false, true, false, false))));
                add(
                    "map",
                    List.of(new SeatMap("A1", true, Set.of("student"), new Position(0, 0, 0))));
                add(
                    "travelCompany",
                    new TravelCompanyResponse(
                        "1", "Company", "logo.png", "RC123", null, "rc123", 1L, "WEB"));
                add("busName", "Bus123");
                add(
                    "departure",
                    new PlaceDetailsResponse(
                        "Station A",
                        new PlaceResponse(
                            1,
                            "Station A",
                            "station-a",
                            "City A",
                            "State A",
                            "Country A",
                            "Terminal A",
                            "Address",
                            1D,
                            2D,
                            "1"),
                        LocalDateTime.now().plusHours(1),
                        "10:00",
                        new ScheduleResponse("2024-10-26", "10:00", "America/Sao_Paulo")));
                add(
                    "arrival",
                    new PlaceDetailsResponse(
                        "Station B",
                        new PlaceResponse(
                            2,
                            "Station B",
                            "station-b",
                            "City B",
                            "State B",
                            "Country B",
                            "Terminal B",
                            "Address",
                            1D,
                            2D,
                            "2"),
                        LocalDateTime.now().plusHours(2),
                        "12:00",
                        new ScheduleResponse("2024-10-26", "12:00", "America/Sao_Paulo")));
                add("from", "Station A");
                add("to", "Station B");
                add("metadata", Map.of("key", "value"));
                add("availableSeats", 30);
                add("bus", new BusResponse("Bus123", "Deluxe"));
                add("type", "DIRECT");
                add("lowFareAvailableSeats", 5);
                add("lowFare", true);
                add("originRemoteCode", 100L);
                add("destinationRemoteCode", 200L);
                add("duration", "2h");
                add("cached", false);
              }
            });
  }
}
