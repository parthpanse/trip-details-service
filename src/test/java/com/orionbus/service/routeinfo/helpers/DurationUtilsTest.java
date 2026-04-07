package com.orionbus.service.routeinfo.helpers;

import static org.junit.jupiter.api.Assertions.*;

import com.orionbus.service.routeinfo.controller.outbound.ScheduleResponse;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryStopSchedule;
import java.util.stream.Stream;
import org.joda.time.DateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DurationUtilsTest {

  static Stream<Arguments> scheduleResponseProvider() {
    return Stream.of(
        org.junit.jupiter.params.provider.Arguments.of(
            new ScheduleResponse("2024-06-01", "10:00:00", "America/Sao_Paulo"),
            new ScheduleResponse("2024-06-01", "12:30:00", "America/Sao_Paulo"),
            "2h 30m"),
        org.junit.jupiter.params.provider.Arguments.of(
            new ScheduleResponse("2024-06-01", "10:00:00", "America/Sao_Paulo"),
            new ScheduleResponse("2024-06-01", "10:00:00", "America/Sao_Paulo"),
            "1h 0m"),
        org.junit.jupiter.params.provider.Arguments.of(
            new ScheduleResponse("2024-06-01", "10:00:00", "America/Sao_Paulo"),
            new ScheduleResponse("2024-06-03", "12:00:00", "America/Sao_Paulo"),
            "2d 2h 0m"));
  }

  @ParameterizedTest
  @MethodSource("scheduleResponseProvider")
  void shouldReturnDurationForScheduleResponseCases(
      ScheduleResponse dep, ScheduleResponse arr, String expected) {
    String duration = DurationUtils.getDuration(dep, arr);
    assertEquals(expected, duration);
  }

  @Test
  void shouldReturnDurationForJ3RouteItinerarySchedule() {
    J3RouteItineraryStopSchedule dep = new J3RouteItineraryStopSchedule("2025-06-06", "19:00");
    J3RouteItineraryStopSchedule arr = new J3RouteItineraryStopSchedule("2025-06-06", "19:00");
    String duration = DurationUtils.getDuration(dep, arr);
    assertEquals("1h 0m", duration);
  }

  @Test
  void shouldReturnDurationForDateTimeObjects() {
    DateTime dep = new DateTime(2024, 6, 1, 8, 0, 0);
    DateTime arr = new DateTime(2024, 6, 1, 9, 45, 0);
    String duration = DurationUtils.getDuration(dep, arr);
    assertEquals("1h 45m", duration);
  }

  @Test
  void shouldThrownIllegalArgumentExceptionWhenArrivalIsBeforeThanDeparture() {
    ScheduleResponse dep = new ScheduleResponse("2024-06-01", "12:00:00", "America/Sao_Paulo");
    ScheduleResponse arr = new ScheduleResponse("2024-06-01", "10:00:00", "America/Sao_Paulo");
    assertThrows(
        IllegalArgumentException.class,
        () -> {
          DurationUtils.getDuration(dep, arr);
        });
  }
}
