package com.orionbus.service.routeinfo.controller.outbound;

import com.orionbus.service.routeinfo.payload.J3SeatPositionDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Position {
  private int x;
  private int y;
  private int z;

  public static Position valueOf(J3SeatPositionDTO novaSeatPositionDTO) {
    return new Position(
        novaSeatPositionDTO.getX(), novaSeatPositionDTO.getY(), novaSeatPositionDTO.getZ());
  }
}
