package com.orionbus.service.routeinfo.client.journeys;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Validation {
  private Boolean uniquePassengerNameAndDocument;
}
