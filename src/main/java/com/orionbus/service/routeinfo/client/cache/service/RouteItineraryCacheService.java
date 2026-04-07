package com.orionbus.service.routeinfo.client.cache.service;

import com.orionbus.service.routeinfo.client.cache.controller.inbound.Wildcard;
import com.orionbus.service.routeinfo.client.cache.controller.outbound.CacheKey;
import com.orionbus.service.routeinfo.client.cache.config.RedisProperties;
import com.orionbus.service.routeinfo.controller.inbound.RouteItineraryRequest;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryDTO;
import com.orionbus.service.routeinfo.fault.RedisIllegalArgumentException;
import jakarta.validation.Valid;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.cache.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
public class RouteItineraryCacheService {
  private final RedisProperties cacheProperties;
  private final RedisTemplate<String, J3RouteItineraryDTO> routeItineraryRedisTemplate;

  @Value("${route.schedule.cache.expiration.days:7}")
  private int routeItineraryCacheExpirationDays;

  public J3RouteItineraryDTO getRouteItinerary(RouteItineraryRequest inbound) {
    var cacheKey = getCacheKey(inbound);
    try {
      return getCacheValueByKey(cacheKey);
    } catch (Exception e) {
      return null;
    }
  }

  public J3RouteItineraryDTO getCacheValueByKey(String key) throws RedisIllegalArgumentException {
    J3RouteItineraryDTO schedule = null;
    try {
      schedule = routeItineraryRedisTemplate.opsForValue().get(key);
    } catch (Exception e) {
      log.error("Error while fetching cached entry for key: {}", key, e);
    }

    if (schedule == null) {
      throw new RedisIllegalArgumentException("No cache entry found for the provided key: " + key);
    }

    return schedule;
  }

  public CacheKey getCacheKeysByWildcard(@Valid Wildcard wildcard)
      throws RedisIllegalArgumentException {
    String pattern = wildcard.getPattern();
    Set<String> keys = getKeys(pattern);
    if (keys.isEmpty()) {
      throw new RedisIllegalArgumentException(
          "No cache entries found for the provided wildcard pattern: " + pattern);
    }
    return new CacheKey(keys);
  }

  public CacheKey deleteCacheEntriesByWildcard(@Valid Wildcard wildcard)
      throws RedisIllegalArgumentException {
    String pattern = wildcard.getPattern();
    Set<String> keysToDelete = getKeys(pattern);
    if (!keysToDelete.isEmpty()) {
      try {
        routeItineraryRedisTemplate.delete(keysToDelete);
      } catch (Exception e) {
        log.error("Error while deleting cache entries for pattern: {}", pattern, e);
      }
    } else {
      throw new RedisIllegalArgumentException(
          "No cache entries found for the provided wildcard pattern: " + pattern);
    }

    return new CacheKey(keysToDelete);
  }

  public Set<String> getKeys(String pattern) {
    try {
      return routeItineraryRedisTemplate.keys(pattern);
    } catch (Exception e) {
      log.error("Error while fetching keys with pattern: {}", pattern, e);
      return Set.of();
    }
  }

  public void saveItineraryCache(RouteItineraryRequest inbound, J3RouteItineraryDTO schedule) {
    var cacheKey = getCacheKey(inbound);
    var expirationDuration =
        Duration.between(
            LocalDateTime.now(), LocalDateTime.now().plusDays(routeItineraryCacheExpirationDays));
    try {
      routeItineraryRedisTemplate.opsForValue().set(cacheKey, schedule, expirationDuration);
    } catch (Exception e) {
      log.error("Error while saving cached entry for key: {}", cacheKey, e);
    }
  }

  private String getCacheKey(RouteItineraryRequest req) {
    return String.format(
        "schedule:%s-%s-%s-%s-%s",
        req.originRemoteCode(),
        req.destinationRemoteCode(),
        req.group(),
        req.service(),
        req.bookingEngine());
  }
}
