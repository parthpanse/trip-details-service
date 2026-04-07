package com.orionbus.service.routeinfo.payload.schedule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class J3RouteItineraryStop {
  private String duration;
  private J3RouteItineraryStopSchedule departure;
  private J3RouteItineraryStopSchedule arrival;
  private J3RouteItineraryStopPlace place;
}
