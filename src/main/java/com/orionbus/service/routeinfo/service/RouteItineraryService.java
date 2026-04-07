package com.orionbus.service.routeinfo.service;

import com.orionbus.service.routeinfo.client.nova.provider.J3ServiceClientProvider;
import com.orionbus.service.routeinfo.client.cache.service.RouteItineraryCacheService;
import com.orionbus.service.routeinfo.controller.inbound.RouteItineraryRequest;
import com.orionbus.service.routeinfo.controller.outbound.schedule.RouteItineraryResponse;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryDTO;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryRoute;
import com.orionbus.service.routeinfo.transformer.RouteItineraryResponseMapper;
import com.orionbus.service.routeinfo.channel.EventStreamItineraryScreenshot;
import com.orionbus.service.routeinfo.helpers.Base64JsonUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
public class RouteItineraryService {
  private final J3ServiceClientProvider novaServiceClientProvider;
  private final RouteItineraryCacheService routeItineraryCacheService;
  private final RouteItineraryEventStreamService scheduleEventStreamService;

  private List<RouteItineraryRequest> decodeItinerary(String scheduleEncoded) {
    return Base64JsonUtils.decode(scheduleEncoded, new TypeReference<>() {});
  }

  public List<RouteItineraryResponse> getRouteItinerary(String scheduleEncoded) {
    var scheduleRequests = decodeItinerary(scheduleEncoded);
    List<RouteItineraryResponse> scheduleResponses = new ArrayList<>();

    for (RouteItineraryRequest inbound : scheduleRequests) {
      var outbound = getRouteItinerary(inbound);
      if (outbound != null) {
        scheduleResponses.add(RouteItineraryResponseMapper.from(inbound, outbound));
      }
    }
    //    sendEvent(scheduleRequests, scheduleResponses);
    return scheduleResponses;
  }

  private J3RouteItineraryDTO getRouteItinerary(RouteItineraryRequest inbound) {
    J3RouteItineraryDTO schedule = routeItineraryCacheService.getRouteItinerary(inbound);
    if (schedule == null) {
      var novaServiceClient = novaServiceClientProvider.getJ3ServiceClient(inbound.bookingEngine());
      schedule =
          novaServiceClient.getRouteItinerary(
              inbound.originRemoteCode(),
              inbound.destinationRemoteCode(),
              inbound.service(),
              inbound.group(),
              inbound.routeDate());
      if (schedule != null && !schedule.isEmpty()) {
        routeItineraryCacheService.saveItineraryCache(inbound, schedule);
      }
    } else {
      fixItineraryDates(inbound, schedule);
    }
    return schedule;
  }

  private void fixItineraryDates(RouteItineraryRequest inbound, J3RouteItineraryDTO schedule) {
    var dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    var dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    J3RouteItineraryRoute route = schedule.getRoutes().getFirst();

    var departureDateTimeParsed =
        parseDateTime(
            route.getDeparture().getDate(), route.getDeparture().getTime(), dateTimeFormatter);
    var arrivalDateTimeParsed =
        parseDateTime(
            route.getArrival().getDate(), route.getArrival().getTime(), dateTimeFormatter);

    var inboundedDateTimeParsed = LocalDate.parse(inbound.routeDate(), dateFormatter);

    long differenceDays = ChronoUnit.DAYS.between(departureDateTimeParsed, inboundedDateTimeParsed);

    updateRouteDates(
        route, differenceDays, dateFormatter, departureDateTimeParsed, arrivalDateTimeParsed);
    updateTransitStopsDates(route, differenceDays, dateTimeFormatter, dateFormatter);
  }

  private LocalDate parseDateTime(String date, String time, DateTimeFormatter formatter) {
    return LocalDate.parse(date + " " + time, formatter);
  }

  private void updateRouteDates(
      J3RouteItineraryRoute route,
      long differenceDays,
      DateTimeFormatter dateFormatter,
      LocalDate departureDateTimeParsed,
      LocalDate arrivalDateTimeParsed) {
    var newDepartureDateTime = departureDateTimeParsed.plusDays(differenceDays);
    var newArrivalDateTime = arrivalDateTimeParsed.plusDays(differenceDays);

    route.getDeparture().setDate(newDepartureDateTime.format(dateFormatter));
    route.getArrival().setDate(newArrivalDateTime.format(dateFormatter));
  }

  private void updateTransitStopsDates(
      J3RouteItineraryRoute route,
      long differenceDays,
      DateTimeFormatter dateTimeFormatter,
      DateTimeFormatter dateFormatter) {
    for (var stop : route.getTransitStops()) {
      var stopDepartureDateTime =
          parseDateTime(
              stop.getDeparture().getDate(), stop.getDeparture().getTime(), dateTimeFormatter);
      var stopArrivalDateTime =
          parseDateTime(
              stop.getArrival().getDate(), stop.getArrival().getTime(), dateTimeFormatter);

      var stopNewDepartureDateTime = stopDepartureDateTime.plusDays(differenceDays);
      var stopNewArrivalDateTime = stopArrivalDateTime.plusDays(differenceDays);

      stop.getDeparture().setDate(stopNewDepartureDateTime.format(dateFormatter));
      stop.getArrival().setDate(stopNewArrivalDateTime.format(dateFormatter));
    }
  }

  private void sendEvent(List<RouteItineraryRequest> inbound, List<RouteItineraryResponse> outbound) {
    EventStreamItineraryScreenshot event =
        EventStreamItineraryScreenshot.builder().inbound(inbound).outbound(outbound).build();
    scheduleEventStreamService.send(event);
  }
}
