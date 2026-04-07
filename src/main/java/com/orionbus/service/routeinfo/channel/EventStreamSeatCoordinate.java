package com.orionbus.service.routeinfo.channel;

import com.orionbus.service.routeinfo.controller.outbound.Position;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventStreamSeatCoordinate {
  private int x;
  private int y;
  private int z;

  public static EventStreamSeatCoordinate from(Position position) {
    return new EventStreamSeatCoordinate(position.getX(), position.getY(), position.getZ());
  }
}
