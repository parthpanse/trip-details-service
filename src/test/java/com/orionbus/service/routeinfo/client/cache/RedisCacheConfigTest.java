package com.orionbus.service.routeinfo.client.cache;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import com.orionbus.service.routeinfo.client.cache.config.RedisCacheConfig;
import com.orionbus.service.routeinfo.client.cache.config.RedisProperties;
import com.orionbus.service.routeinfo.controller.outbound.RouteDetailsResponse;
import com.orionbus.service.routeinfo.payload.J3RouteDetailsDTO;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.cache.connection.RedisConnectionFactory;
import org.springframework.data.cache.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.cache.core.RedisTemplate;
import org.springframework.data.cache.encoder.StringRedisSerializer;

class RedisCacheConfigTest {

  private RedisCacheConfig cacheCacheConfig;
  private RedisConnectionFactory cacheConnectionFactory;
  private RedisProperties cacheProperties;

  @BeforeEach
  void setUp() {
    cacheCacheConfig = new RedisCacheConfig();
    cacheConnectionFactory = mock(RedisConnectionFactory.class);
    cacheProperties = mock(RedisProperties.class);
  }

  @Test
  void shouldReturnRedisTemplateForSeatMap() {
    RedisTemplate<String, RouteDetailsResponse> template =
        cacheCacheConfig.seatMapRedisTemplate(cacheConnectionFactory);
    assertNotNull(template);
    assertNotNull(template.getConnectionFactory());
    assertNotNull(template.getKeySerializer());
    assertNotNull(template.getValueSerializer());
    assertTrue(template.getKeySerializer() instanceof StringRedisSerializer);
  }

  @Test
  void shouldReturnGenericRedisTemplate() {
    RedisTemplate<String, J3RouteDetailsDTO> template =
        cacheCacheConfig.cacheTemplate(cacheConnectionFactory, J3RouteDetailsDTO.class);
    assertNotNull(template);
    assertNotNull(template.getConnectionFactory());
    assertNotNull(template.getKeySerializer());
    assertNotNull(template.getValueSerializer());
    assertTrue(template.getKeySerializer() instanceof StringRedisSerializer);
  }

  @Test
  void shouldReturnLettuceConnectionFactoryWhenClusterEnabled() {
    when(cacheProperties.getHost()).thenReturn("localhost");
    when(cacheProperties.getPort()).thenReturn(6379);
    when(cacheProperties.getMaxTotal()).thenReturn(10);
    when(cacheProperties.getMaxIdle()).thenReturn(5);
    when(cacheProperties.getMinIdle()).thenReturn(1);
    when(cacheProperties.getMaxWait()).thenReturn(Duration.ofSeconds(2));
    when(cacheProperties.getEvictionRun()).thenReturn(Duration.ofSeconds(5));
    when(cacheProperties.getCommandTimeout()).thenReturn(Duration.ofSeconds(10));
    when(cacheProperties.getShutdownTimeout()).thenReturn(Duration.ofSeconds(5));
    RedisConnectionFactory factory = cacheCacheConfig.cacheConnectionFactory(cacheProperties);
    assertNotNull(factory);
    assertTrue(factory instanceof LettuceConnectionFactory);
  }
}
