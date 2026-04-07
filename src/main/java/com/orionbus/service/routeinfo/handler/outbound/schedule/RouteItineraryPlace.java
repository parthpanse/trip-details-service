package com.orionbus.service.routeinfo.controller.outbound.schedule;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteItineraryPlace {
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private Long id;

  private String name;
}
