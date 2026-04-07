package com.orionbus.service.routeinfo.client.cache.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import com.orionbus.service.routeinfo.client.cache.controller.inbound.Wildcard;
import com.orionbus.service.routeinfo.client.cache.controller.outbound.CacheKey;
import com.orionbus.service.routeinfo.client.cache.service.RouteItineraryCacheService;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryDTO;
import com.orionbus.service.routeinfo.fault.RedisIllegalArgumentException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v4/cache")
@Tag(name = "RedisController", description = "Controller for managing Redis cache operations")
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
public class RedisController {
  private final RouteItineraryCacheService routeItineraryCacheService;

  @Operation(
      summary = "Get route schedule cache value from Redis",
      description =
          "Retrieve the route schedule cache value based on the provided key from Redis cache.")
  @GetMapping(value = "/schedule/value/{key}", produces = APPLICATION_JSON_VALUE)
  public J3RouteItineraryDTO getItineraryCacheValue(@PathVariable String key)
      throws RedisIllegalArgumentException {
    return routeItineraryCacheService.getCacheValueByKey(key);
  }

  @Operation(
      summary = "Get cache keys by wildcard pattern",
      description = "Retrieve cache keys matching a wildcard pattern from Redis cache")
  @PostMapping(produces = APPLICATION_JSON_VALUE)
  public CacheKey getCacheKeysByWildcard(@RequestBody @Valid Wildcard wildcard)
      throws RedisIllegalArgumentException {
    return routeItineraryCacheService.getCacheKeysByWildcard(wildcard);
  }

  @Operation(
      summary = "Delete Cache Entries in Redis",
      description = "Delete cache entries in Redis based on a wildcard pattern.")
  @DeleteMapping(produces = APPLICATION_JSON_VALUE)
  public CacheKey deleteCacheEntriesByWildcard(@RequestBody @Valid Wildcard wildcard)
      throws RedisIllegalArgumentException {
    return routeItineraryCacheService.deleteCacheEntriesByWildcard(wildcard);
  }
}
