package com.orionbus.service.routeinfo.client.cache.controller.outbound;

import java.util.Set;
import lombok.Data;

@Data
public class CacheKey {
  private int size;
  private Set<String> keys;

  public CacheKey(Set<String> keys) {
    this.keys = keys;
    this.size = keys != null ? keys.size() : 0;
  }
}
