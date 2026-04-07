package com.orionbus.service.routeinfo.channel;

import com.orionbus.service.routeinfo.controller.outbound.SeatMap;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class EventStreamSeat {
  private String number;
  private Boolean available;
  private EventStreamSeatCoordinate coordinate;

  public static EventStreamSeat from(SeatMap seatMap) {
    var eventStreamSeatCoordinate = EventStreamSeatCoordinate.from(seatMap.getPosition());
    return EventStreamSeat.builder()
        .number(seatMap.getLabel())
        .available(seatMap.getAvailable())
        .coordinate(eventStreamSeatCoordinate)
        .build();
  }
}
