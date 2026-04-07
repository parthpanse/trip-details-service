package com.orionbus.service.routeinfo.payload.schedule;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class J3RouteItineraryRoute {
  private String group;
  private String service;
  private J3RouteItinerarySchedule departure;
  private J3RouteItinerarySchedule arrival;
  private List<J3RouteItineraryStop> transitStops;
}
