package com.orionbus.service.routeinfo.client.cache;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.loader.FixtureFactoryLoader;
import com.orionbus.service.routeinfo.client.cache.config.RedisProperties;
import com.orionbus.service.routeinfo.client.cache.service.SeatMapCacheService;
import com.orionbus.service.routeinfo.controller.outbound.RouteDetailsResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.cache.core.RedisTemplate;
import org.springframework.data.cache.core.ValueOperations;

class SeatMapCacheServiceTest {

  private SeatMapCacheService seatMapCacheService;
  private RedisProperties cacheProperties;
  private RedisTemplate<String, RouteDetailsResponse> seatMapRedisTemplate;
  private ValueOperations<String, RouteDetailsResponse> valueOperations;

  @BeforeEach
  void setUp() {
    cacheProperties = mock(RedisProperties.class);
    seatMapRedisTemplate = mock(RedisTemplate.class);
    valueOperations = mock(ValueOperations.class);
    when(seatMapRedisTemplate.opsForValue()).thenReturn(valueOperations);
    seatMapCacheService = new SeatMapCacheService(cacheProperties, seatMapRedisTemplate);
    FixtureFactoryLoader.loadTemplates("com.orionbus.service.routeinfo.templates");
  }

  @Test
  void shouldReturnSeatMapWhenCacheHit() {
    String cacheKey = "testKey";
    RouteDetailsResponse routeDetailsResponse =
        Fixture.from(RouteDetailsResponse.class).gimme("valid");
    when(valueOperations.get("testKey-discount-false")).thenReturn(routeDetailsResponse);
    RouteDetailsResponse actualSeatMap = seatMapCacheService.getSeatMap(cacheKey, false);
    assertNotNull(actualSeatMap);
    assertEquals(routeDetailsResponse, actualSeatMap);
  }

  @Test
  void shouldReturnNullWhenCacheMiss() {
    String cacheKey = "testKey";
    when(valueOperations.get("testKey-discount-false")).thenReturn(null);
    RouteDetailsResponse actualSeatMap = seatMapCacheService.getSeatMap(cacheKey, false);
    assertNull(actualSeatMap);
  }

  @Test
  void shouldReturnNullWhenExceptionOccurs() {
    String cacheKey = "testKey";
    when(valueOperations.get("testKey-discount-false")).thenThrow(new RuntimeException());
    RouteDetailsResponse actualSeatMap = seatMapCacheService.getSeatMap(cacheKey, false);
    assertNull(actualSeatMap);
  }

  @Test
  void shouldSaveSeatMapToCache() {
    RouteDetailsResponse routeDetailsResponse =
        Fixture.from(RouteDetailsResponse.class).gimme("valid");
    String cacheKey = routeDetailsResponse.getUuid();
    when(cacheProperties.getCacheCleanupTime()).thenReturn(LocalDateTime.now().toLocalTime());
    when(cacheProperties.getCacheExtendedTTL()).thenReturn(Duration.ofDays(1));
    seatMapCacheService.saveSeatMapToCache(cacheKey, false, routeDetailsResponse);
    verify(valueOperations)
        .set(contains("discount-false"), eq(routeDetailsResponse), any(Duration.class));
  }

  @Test
  void shouldLogErrorWhenSavingToCacheThrowsException() {
    String cacheKey = "testKey";
    RouteDetailsResponse routeDetailsResponse =
        Fixture.from(RouteDetailsResponse.class).gimme("valid");
    when(cacheProperties.getCacheCleanupTime()).thenReturn(LocalDateTime.now().toLocalTime());
    when(cacheProperties.getCacheExtendedTTL()).thenReturn(Duration.ofDays(1));
    doThrow(new RuntimeException())
        .when(valueOperations)
        .set(eq("testKey-discount-false"), eq(routeDetailsResponse), any(Duration.class));
    seatMapCacheService.saveSeatMapToCache(cacheKey, false, routeDetailsResponse);
    verify(valueOperations)
        .set(contains("discount-false"), eq(routeDetailsResponse), any(Duration.class));
  }

  @Test
  void shouldReturnExtendedTTLWhenDepartureDateIsAfterExtendedTTL() {
    LocalDate departureDate = LocalDate.now().plusDays(20);
    when(cacheProperties.getCacheCleanupTime()).thenReturn(LocalDateTime.now().toLocalTime());
    when(cacheProperties.getCacheExtendedTTL()).thenReturn(Duration.ofDays(2));
    Duration expirationDuration = seatMapCacheService.getExpirationDuration(departureDate);
    assertNotNull(expirationDuration);
    assertTrue(expirationDuration.toHours() > 24);
  }

  @Test
  void shouldReturnNextDayTTLWhenDepartureDateIsBeforeExtendedTTL() {
    LocalDate departureDate = LocalDate.now();
    when(cacheProperties.getCacheCleanupTime()).thenReturn(LocalDateTime.now().toLocalTime());
    when(cacheProperties.getCacheExtendedTTL()).thenReturn(Duration.ofDays(1));
    Duration expirationDuration = seatMapCacheService.getExpirationDuration(departureDate);
    assertNotNull(expirationDuration);
    assertTrue(expirationDuration.toHours() <= 24);
  }
}
