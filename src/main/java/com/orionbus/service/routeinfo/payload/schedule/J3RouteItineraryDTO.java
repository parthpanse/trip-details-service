package com.orionbus.service.routeinfo.payload.schedule;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class J3RouteItineraryDTO {
  private List<J3RouteItineraryRoute> routes;

  public boolean isEmpty() {
    return routes == null
        || routes.isEmpty()
        || routes.getFirst().getTransitStops() == null
        || routes.getFirst().getTransitStops().isEmpty();
  }
}
