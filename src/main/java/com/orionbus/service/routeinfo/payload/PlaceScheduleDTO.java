package com.orionbus.service.routeinfo.payload;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceScheduleDTO {
  private LocalDateTime dateTime;
  private String time;
  private ScheduleDTO scheduleDto;
}
