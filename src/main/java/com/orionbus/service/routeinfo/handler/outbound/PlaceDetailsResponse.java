package com.orionbus.service.routeinfo.controller.outbound;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceDetailsResponse {
  private String placeName;
  private PlaceResponse place;
  private LocalDateTime dateTime;
  private String time;
  private ScheduleResponse schedule;
}
