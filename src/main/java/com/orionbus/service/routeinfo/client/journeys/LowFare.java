package com.orionbus.service.routeinfo.client.journeys;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LowFare {
  private Boolean active;
  private Integer availableSeats;
  private BigDecimal price;
}
