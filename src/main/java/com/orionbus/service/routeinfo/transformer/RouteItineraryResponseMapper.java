package com.orionbus.service.routeinfo.transformer;

import com.orionbus.service.routeinfo.controller.inbound.RouteItineraryRequest;
import com.orionbus.service.routeinfo.controller.outbound.schedule.RouteItineraryPlace;
import com.orionbus.service.routeinfo.controller.outbound.schedule.RouteItineraryResponse;
import com.orionbus.service.routeinfo.controller.outbound.schedule.RouteItinerarySchedule;
import com.orionbus.service.routeinfo.controller.outbound.schedule.RouteItineraryStop;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryDTO;
import com.orionbus.service.routeinfo.helpers.DurationUtils;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RouteItineraryResponseMapper {
  public static RouteItineraryResponse from(
      RouteItineraryRequest routeItineraryRequest, J3RouteItineraryDTO novaRouteItineraryDTO) {
    if (novaRouteItineraryDTO == null
        || novaRouteItineraryDTO.getRoutes() == null
        || novaRouteItineraryDTO.getRoutes().isEmpty()
        || novaRouteItineraryDTO.getRoutes().getFirst().getTransitStops() == null
        || novaRouteItineraryDTO.getRoutes().getFirst().getTransitStops().isEmpty()) {
      return RouteItineraryResponse.builder().build();
    }

    var schedule = novaRouteItineraryDTO.getRoutes().getFirst();
    var scheduleDeparture = schedule.getDeparture();
    var scheduleArrival = schedule.getArrival();

    var orderCounter = new AtomicInteger(1);
    List<RouteItineraryStop> stops =
        schedule.getTransitStops().stream()
            .map(
                s ->
                    RouteItineraryStop.builder()
                        .place(RouteItineraryPlace.builder().name(s.getPlace().getName()).build())
                        .stopOrder(orderCounter.getAndIncrement())
                        .duration(DurationUtils.getDuration(s.getArrival(), s.getDeparture()))
                        .departure(
                            RouteItinerarySchedule.builder()
                                .date(s.getDeparture().getDate())
                                .time(s.getDeparture().getTime())
                                .build())
                        .arrival(
                            RouteItinerarySchedule.builder()
                                .date(s.getArrival().getDate())
                                .time(s.getArrival().getTime())
                                .build())
                        .build())
            .toList();
    RouteItinerarySchedule departureSchedule =
        RouteItinerarySchedule.builder()
            .date(scheduleDeparture.getDate())
            .time(scheduleDeparture.getTime())
            .name(routeItineraryRequest.originName())
            .slug(routeItineraryRequest.originSlug())
            .build();
    RouteItinerarySchedule arrivalSchedule =
        RouteItinerarySchedule.builder()
            .date(scheduleArrival.getDate())
            .time(scheduleArrival.getTime())
            .name(routeItineraryRequest.destinationName())
            .slug(routeItineraryRequest.destinationSlug())
            .build();
    return RouteItineraryResponse.builder()
        .scheduleStops(stops)
        .arrival(arrivalSchedule)
        .departure(departureSchedule)
        .leg(routeItineraryRequest.leg() != null ? Integer.parseInt(routeItineraryRequest.leg()) : 1)
        .build();
  }
}
