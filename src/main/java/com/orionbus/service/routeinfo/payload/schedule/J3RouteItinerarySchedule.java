package com.orionbus.service.routeinfo.payload.schedule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class J3RouteItinerarySchedule {
  private String date;
  private String time;
  private J3RouteItineraryPlace place;
}
