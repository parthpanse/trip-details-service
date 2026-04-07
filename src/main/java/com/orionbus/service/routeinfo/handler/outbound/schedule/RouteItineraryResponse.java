package com.orionbus.service.routeinfo.controller.outbound.schedule;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteItineraryResponse {
  private RouteItinerarySchedule departure;
  private RouteItinerarySchedule arrival;
  private List<RouteItineraryStop> scheduleStops;
  private Integer leg;
}
