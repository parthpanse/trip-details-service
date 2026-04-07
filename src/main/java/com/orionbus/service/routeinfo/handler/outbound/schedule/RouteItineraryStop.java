package com.orionbus.service.routeinfo.controller.outbound.schedule;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RouteItineraryStop {
  private Integer stopOrder;
  private String duration;
  private RouteItinerarySchedule departure;
  private RouteItinerarySchedule arrival;
  private RouteItineraryPlace place;
}
