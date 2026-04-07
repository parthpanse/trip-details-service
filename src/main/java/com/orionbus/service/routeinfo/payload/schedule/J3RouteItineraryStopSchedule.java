package com.orionbus.service.routeinfo.payload.schedule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class J3RouteItineraryStopSchedule {
  private String date;
  private String time;
}
