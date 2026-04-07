package com.orionbus.service.routeinfo.transformer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.loader.FixtureFactoryLoader;
import com.orionbus.service.routeinfo.controller.inbound.RouteItineraryRequest;
import com.orionbus.service.routeinfo.controller.outbound.schedule.RouteItineraryResponse;
import com.orionbus.service.routeinfo.controller.outbound.schedule.RouteItinerarySchedule;
import com.orionbus.service.routeinfo.controller.outbound.schedule.RouteItineraryStop;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryDTO;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryRoute;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class RouteItineraryResponseMapperTest {

  @BeforeAll
  static void setup() {
    FixtureFactoryLoader.loadTemplates("com.orionbus.service.routeinfo.templates");
  }

  @Test
  void shouldReturnEmptyResponseWhenDtoIsNull() {
    RouteItineraryResponse outbound = RouteItineraryResponseMapper.from(null, null);
    assertNotNull(outbound);
    assertNull(outbound.getItineraryStops());
    assertNull(outbound.getArrival());
    assertNull(outbound.getDeparture());
  }

  @Test
  void shouldReturnEmptyResponseWhenRoutesIsNull() {
    RouteItineraryRequest routeItineraryRequest =
        new RouteItineraryRequest(
            "6763",
            "152",
            "3116",
            "2025-06-06",
            "RIODC",
            "booking_engine_nova",
            null,
            "sao-paulo-sp",
            "Sao Paulo - SP",
            "rio-de-janeiro-rj",
            "Rio de Janeiro - RJ",
            "2");
    J3RouteItineraryDTO payload = J3RouteItineraryDTO.builder().routes(null).build();
    RouteItineraryResponse outbound = RouteItineraryResponseMapper.from(routeItineraryRequest, payload);
    assertNotNull(outbound);
    assertNull(outbound.getItineraryStops());
    assertNull(outbound.getArrival());
    assertNull(outbound.getDeparture());
  }

  @Test
  void shouldReturnEmptyResponseWhenRoutesIsEmpty() {
    RouteItineraryRequest routeItineraryRequest =
        new RouteItineraryRequest(
            "6763",
            "152",
            "3116",
            "2025-06-06",
            "RIODC",
            "booking_engine_nova",
            null,
            "sao-paulo-sp",
            "Sao Paulo - SP",
            "rio-de-janeiro-rj",
            "Rio de Janeiro - RJ",
            "2");
    J3RouteItineraryDTO payload = J3RouteItineraryDTO.builder().routes(List.of()).build();
    RouteItineraryResponse outbound = RouteItineraryResponseMapper.from(routeItineraryRequest, payload);
    assertNotNull(outbound);
    assertNull(outbound.getItineraryStops());
    assertNull(outbound.getArrival());
    assertNull(outbound.getDeparture());
  }

  @Test
  void shouldReturnEmptyResponseWhenTransitStopsIsNull() {
    RouteItineraryRequest routeItineraryRequest =
        new RouteItineraryRequest(
            "6763",
            "152",
            "3116",
            "2025-06-06",
            "RIODC",
            "booking_engine_nova",
            null,
            "sao-paulo-sp",
            "Sao Paulo - SP",
            "rio-de-janeiro-rj",
            "Rio de Janeiro - RJ",
            "2");
    J3RouteItineraryRoute route = J3RouteItineraryRoute.builder().transitStops(null).build();
    J3RouteItineraryDTO payload = J3RouteItineraryDTO.builder().routes(List.of(route)).build();
    RouteItineraryResponse outbound = RouteItineraryResponseMapper.from(routeItineraryRequest, payload);
    assertNotNull(outbound);
    assertNull(outbound.getItineraryStops());
    assertNull(outbound.getArrival());
    assertNull(outbound.getDeparture());
  }

  @Test
  void shouldReturnEmptyResponseWhenTransitStopsIsEmpty() {
    RouteItineraryRequest routeItineraryRequest =
        new RouteItineraryRequest(
            "6763",
            "152",
            "3116",
            "2025-06-06",
            "RIODC",
            "booking_engine_nova",
            null,
            "sao-paulo-sp",
            "Sao Paulo - SP",
            "rio-de-janeiro-rj",
            "Rio de Janeiro - RJ",
            "2");
    J3RouteItineraryRoute route = J3RouteItineraryRoute.builder().transitStops(List.of()).build();
    J3RouteItineraryDTO payload = J3RouteItineraryDTO.builder().routes(List.of(route)).build();
    RouteItineraryResponse outbound = RouteItineraryResponseMapper.from(routeItineraryRequest, payload);
    assertNotNull(outbound);
    assertNull(outbound.getItineraryStops());
    assertNull(outbound.getArrival());
    assertNull(outbound.getDeparture());
  }

  @Test
  void shouldMapAllFieldsWhenDtoIsValid() {
    RouteItineraryRequest routeItineraryRequest =
        new RouteItineraryRequest(
            "6763",
            "152",
            "3116",
            "2025-06-06",
            "RIODC",
            "booking_engine_nova",
            null,
            "sao-paulo-sp",
            "Sao Paulo - SP",
            "rio-de-janeiro-rj",
            "Rio de Janeiro - RJ",
            "2");
    J3RouteItineraryDTO payload = Fixture.from(J3RouteItineraryDTO.class).gimme("valid");
    RouteItineraryResponse outbound = RouteItineraryResponseMapper.from(routeItineraryRequest, payload);

    assertNotNull(outbound);
    assertNotNull(outbound.getItineraryStops());
    assertFalse(outbound.getItineraryStops().isEmpty());

    RouteItineraryStop stop = outbound.getItineraryStops().get(0);
    assertNotNull(stop.getPlace());
    assertNotNull(stop.getDuration());
    assertNotNull(stop.getDeparture());
    assertNotNull(stop.getArrival());

    assertNotNull(outbound.getDeparture());
    assertNotNull(outbound.getArrival());

    RouteItinerarySchedule dep = outbound.getDeparture();
    RouteItinerarySchedule arr = outbound.getArrival();
    assertNotNull(dep.getDate());
    assertNotNull(dep.getTime());
    assertNotNull(arr.getDate());
    assertNotNull(arr.getTime());
  }
}
