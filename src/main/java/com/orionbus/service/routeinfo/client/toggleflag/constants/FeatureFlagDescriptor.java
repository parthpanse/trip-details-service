package com.orionbus.service.routeinfo.client.toggleflag.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FeatureFlagDescriptor {
  ENABLES_SEATMAP_CACHE_REDIS(
      "SRCH-1166-seatMapCacheRedis",
      "Enables Redis caching for seat maps, in cases where the gds outbound fails.");

  private final String flag;
  private final String description;
}
