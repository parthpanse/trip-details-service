package com.orionbus.service.routeinfo.payload;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleDTO {
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private String date;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private String time;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private String timezon;
}
