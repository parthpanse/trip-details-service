package com.orionbus.service.routeinfo.transformer;

import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayoutSectionItem;
import com.orionbus.service.routeinfo.payload.J3SeatPositionDTO;

public class J3SeatPositionMapper {

  private J3SeatPositionMapper() throws IllegalAccessException {
    throw new IllegalAccessException();
  }

  public static J3SeatPositionDTO from(J3RouteLayoutSectionItem novaRouteLayoutSectionItem) {
    return J3SeatPositionDTO.builder()
        .x(novaRouteLayoutSectionItem.getX())
        .y(novaRouteLayoutSectionItem.getY())
        .z(novaRouteLayoutSectionItem.getZ() == null ? 0 : novaRouteLayoutSectionItem.getZ())
        .build();
  }
}
