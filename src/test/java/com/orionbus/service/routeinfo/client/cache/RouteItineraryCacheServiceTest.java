package com.orionbus.service.routeinfo.client.cache;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.loader.FixtureFactoryLoader;
import com.orionbus.service.routeinfo.client.cache.controller.inbound.Wildcard;
import com.orionbus.service.routeinfo.client.cache.controller.outbound.CacheKey;
import com.orionbus.service.routeinfo.client.cache.config.RedisProperties;
import com.orionbus.service.routeinfo.client.cache.service.RouteItineraryCacheService;
import com.orionbus.service.routeinfo.controller.inbound.RouteItineraryRequest;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryDTO;
import com.orionbus.service.routeinfo.fault.RedisIllegalArgumentException;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.cache.core.RedisTemplate;
import org.springframework.data.cache.core.ValueOperations;

class RouteItineraryCacheServiceTest {

  @Mock private RedisProperties cacheProperties;
  @Mock private RedisTemplate<String, J3RouteItineraryDTO> cacheTemplate;
  @Mock private ValueOperations<String, J3RouteItineraryDTO> valueOperations;

  @InjectMocks private RouteItineraryCacheService cacheService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    FixtureFactoryLoader.loadTemplates("com.orionbus.service.routeinfo.templates");
    cacheService = new RouteItineraryCacheService(cacheProperties, cacheTemplate);
  }

  @Test
  void getItineraryShouldReturnDTOWhenCacheHit() {
    RouteItineraryRequest inbound =
        new RouteItineraryRequest(
            "6763",
            "152",
            "3116",
            "2025-06-06",
            "RIODC",
            "booking_engine_nova",
            null,
            "sao-paulo-sp",
            "Sao Paulo - SP",
            "rio-de-janeiro-rj",
            "Rio de Janeiro - RJ",
            "2");

    String cacheKey =
        "schedule:"
            + inbound.originRemoteCode()
            + "-"
            + inbound.destinationRemoteCode()
            + "-"
            + inbound.group()
            + "-"
            + inbound.service()
            + "-"
            + inbound.bookingEngine();

    J3RouteItineraryDTO payload = Fixture.from(J3RouteItineraryDTO.class).gimme("valid");

    when(cacheTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get(cacheKey)).thenReturn(payload);

    J3RouteItineraryDTO result = cacheService.getRouteItinerary(inbound);

    assertNotNull(result);
    assertEquals(payload, result);
  }

  @Test
  void getItineraryShouldReturnNullWhenException() {
    RouteItineraryRequest inbound =
        new RouteItineraryRequest(
            "6763",
            "152",
            "3116",
            "2025-06-06",
            "RIODC",
            "booking_engine_nova",
            null,
            "sao-paulo-sp",
            "Sao Paulo - SP",
            "rio-de-janeiro-rj",
            "Rio de Janeiro - RJ",
            "2");

    when(cacheTemplate.opsForValue()).thenThrow(new RuntimeException("Redis error"));

    J3RouteItineraryDTO result = cacheService.getRouteItinerary(inbound);

    assertNull(result);
  }

  @Test
  void getItineraryByKeyShouldReturnDTOWhenCacheHit() {
    String key = "schedule:1-2-3-4-5";
    J3RouteItineraryDTO payload = Fixture.from(J3RouteItineraryDTO.class).gimme("valid");

    when(cacheTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get(key)).thenReturn(payload);

    J3RouteItineraryDTO result = cacheService.getCacheValueByKey(key);

    assertNotNull(result);
    assertEquals(payload, result);
  }

  @Test
  void getItineraryByKeyShouldThrowWhenNotFound() {
    String key = "not-found";

    when(cacheTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get(key)).thenReturn(null);

    assertThrows(RedisIllegalArgumentException.class, () -> cacheService.getCacheValueByKey(key));
  }

  @Test
  void getItineraryByKeyShouldThrowWhenException() {
    String key = "error-key";

    when(cacheTemplate.opsForValue()).thenThrow(new RuntimeException("Redis error"));

    assertThrows(RedisIllegalArgumentException.class, () -> cacheService.getCacheValueByKey(key));
  }

  @Test
  void getCacheKeysByWildcardShouldReturnKeysWhenFound() {
    Wildcard wildcard = mock(Wildcard.class);
    when(wildcard.getPattern()).thenReturn("schedule-*");
    Set<String> keys = Set.of("schedule-1", "schedule-2");

    when(cacheTemplate.keys("schedule-*")).thenReturn(keys);

    CacheKey cacheKey = cacheService.getCacheKeysByWildcard(wildcard);

    assertNotNull(cacheKey);
    assertEquals(keys, cacheKey.getKeys());
  }

  @Test
  void getCacheKeysByWildcardShouldThrowWhenNotFound() {
    Wildcard wildcard = mock(Wildcard.class);
    when(wildcard.getPattern()).thenReturn("schedule-*");

    when(cacheTemplate.keys("schedule-*")).thenReturn(Set.of());

    assertThrows(
        RedisIllegalArgumentException.class, () -> cacheService.getCacheKeysByWildcard(wildcard));
  }

  @Test
  void deleteCacheEntriesByWildcardShouldDeleteWhenFound() {
    Wildcard wildcard = mock(Wildcard.class);
    when(wildcard.getPattern()).thenReturn("schedule-*");
    Set<String> keys = Set.of("schedule-1", "schedule-2");

    when(cacheTemplate.keys("schedule-*")).thenReturn(keys);

    CacheKey cacheKey = cacheService.deleteCacheEntriesByWildcard(wildcard);

    assertNotNull(cacheKey);
    assertEquals(keys, cacheKey.getKeys());
    verify(cacheTemplate).delete(keys);
  }

  @Test
  void deleteCacheEntriesByWildcardShouldThrowWhenNotFound() {
    Wildcard wildcard = mock(Wildcard.class);
    when(wildcard.getPattern()).thenReturn("schedule-*");

    when(cacheTemplate.keys("schedule-*")).thenReturn(Set.of());

    assertThrows(
        RedisIllegalArgumentException.class,
        () -> cacheService.deleteCacheEntriesByWildcard(wildcard));
  }

  @Test
  void getKeysShouldReturnKeysWhenFound() {
    Set<String> keys = Set.of("schedule-1", "schedule-2");
    when(cacheTemplate.keys("schedule-*")).thenReturn(keys);

    Set<String> result = cacheService.getKeys("schedule-*");

    assertEquals(keys, result);
  }

  @Test
  void getKeysShouldReturnEmptyWhenException() {
    when(cacheTemplate.keys("schedule-*")).thenThrow(new RuntimeException("Redis error"));

    Set<String> result = cacheService.getKeys("schedule-*");

    assertTrue(result.isEmpty());
  }

  @Test
  void saveItineraryCacheShouldCallRedisSet() {
    RouteItineraryRequest inbound =
        new RouteItineraryRequest(
            "6763",
            "152",
            "3116",
            "2025-06-06",
            "RIODC",
            "booking_engine_nova",
            null,
            "sao-paulo-sp",
            "Sao Paulo - SP",
            "rio-de-janeiro-rj",
            "Rio de Janeiro - RJ",
            "2");
    J3RouteItineraryDTO payload = Fixture.from(J3RouteItineraryDTO.class).gimme("valid");

    when(cacheTemplate.opsForValue()).thenReturn(valueOperations);

    cacheService.saveItineraryCache(inbound, payload);

    verify(cacheTemplate.opsForValue(), atLeastOnce()).set(anyString(), eq(payload), any());
  }
}
