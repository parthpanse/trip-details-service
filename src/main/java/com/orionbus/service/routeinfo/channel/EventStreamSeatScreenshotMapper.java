package com.orionbus.service.routeinfo.channel;

import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.stream.Collectors.toList;

import com.orionbus.service.routeinfo.controller.outbound.SeatMap;
import com.orionbus.service.routeinfo.controller.outbound.RouteDetailsResponse;
import java.util.List;

public final class EventStreamSeatScreenshotMapper {

  private EventStreamSeatScreenshotMapper() {}

  public static EventStreamSeatScreenshot of(RouteDetailsResponse routeDetailsResponse) {
    var travelCompanyResponse = routeDetailsResponse.getTravelCompany();
    var departureScheduleResponse = routeDetailsResponse.getDeparture().getSchedule();
    var departurePlaceResponse = routeDetailsResponse.getDeparture().getPlace();
    var arrivalScheduleResponse = routeDetailsResponse.getArrival().getSchedule();
    var arrivalPlaceResponse = routeDetailsResponse.getArrival().getPlace();

    return EventStreamSeatScreenshot.builder()
        .travelPrice(routeDetailsResponse.getPrice().get("default").toString())
        .travelCompanyId(Long.parseLong(travelCompanyResponse.getId()))
        .travelCompanyName(travelCompanyResponse.getName())
        .distributorIdentifier("")
        .departureDate(departureScheduleResponse.getDate())
        .departureHour(departureScheduleResponse.getTime())
        .arrivalDate(arrivalScheduleResponse.getDate())
        .arrivalHour(arrivalScheduleResponse.getTime())
        .originId(routeDetailsResponse.getOriginRemoteCode())
        .originCity(departurePlaceResponse.getCity())
        .originState(departurePlaceResponse.getState())
        .destinationId(routeDetailsResponse.getDestinationRemoteCode())
        .destinationCity(arrivalPlaceResponse.getCity())
        .destinationState(arrivalPlaceResponse.getState())
        .serviceCode(routeDetailsResponse.getServiceCode())
        .serviceClass(routeDetailsResponse.getBus().getName())
        .seats(getSeats(routeDetailsResponse.getMap()))
        .clientId(travelCompanyResponse.getClientId())
        .platform(travelCompanyResponse.getPlatform())
        .lowFare(routeDetailsResponse.getLowFare())
        .build();
  }

  private static List<EventStreamSeat> getSeats(List<SeatMap> seatMaps) {
    return seatMaps.stream()
        .map(EventStreamSeat::from)
        .sorted(comparing(EventStreamSeat::getNumber, nullsLast(naturalOrder())))
        .collect(toList());
  }
}
