package com.orionbus.service.routeinfo.controller.outbound;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MapDiscounts {
  private Map<String, Discount> discounts;
}
