package com.orionbus.service.routeinfo.client.cache.service;

import com.orionbus.service.routeinfo.client.cache.config.RedisProperties;
import com.orionbus.service.routeinfo.controller.outbound.RouteDetailsResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.cache.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
public class SeatMapCacheService {

  private final RedisProperties cacheProperties;
  private final RedisTemplate<String, RouteDetailsResponse> seatMapRedisTemplate;

  public RouteDetailsResponse getSeatMap(String uuid, Boolean discount) {
    var cacheKey = getCacheKey(uuid, discount);
    try {
      RouteDetailsResponse seatMapCache = seatMapRedisTemplate.opsForValue().get(cacheKey);
      if (seatMapCache != null) {
        return seatMapCache;
      }
    } catch (Exception e) {
      log.error("Error while fetching cached entry for key: {}", cacheKey, e);
    }
    return null;
  }

  public void saveSeatMapToCache(String uuid, Boolean discount, RouteDetailsResponse seatMap) {
    var cacheKey = getCacheKey(uuid, discount);
    var expirationDuration =
        getExpirationDuration(seatMap.getDeparture().getDateTime().toLocalDate());
    try {
      seatMap.setCached(true);
      seatMapRedisTemplate.opsForValue().set(cacheKey, seatMap, expirationDuration);
    } catch (Exception e) {
      log.error("Error while saving cached entry for key: {}", cacheKey, e);
    } finally {
      seatMap.setCached(false);
    }
  }

  public Duration getExpirationDuration(LocalDate departureDate) {
    var now = LocalDateTime.now();
    if (departureDate
        .atStartOfDay()
        .isAfter(LocalDate.now().atStartOfDay().plus(cacheProperties.getCacheExtendedTTL()))) {
      var expirationTime =
          LocalDate.now()
              .atTime(cacheProperties.getCacheCleanupTime())
              .plus(cacheProperties.getCacheExtendedTTL());
      return Duration.between(now, expirationTime);
    }
    var expirationTime = departureDate.atTime(cacheProperties.getCacheCleanupTime()).plusDays(1);
    return Duration.between(now, expirationTime);
  }

  private String getCacheKey(String uuid, Boolean discount) {
    return uuid + "-discount-" + Boolean.TRUE.equals(discount);
  }
}
