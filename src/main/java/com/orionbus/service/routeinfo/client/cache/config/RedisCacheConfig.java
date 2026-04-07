package com.orionbus.service.routeinfo.client.cache.config;

import com.orionbus.service.routeinfo.client.cache.config.RedisProperties;
import com.orionbus.service.routeinfo.client.cache.encoder.CustomRedisSerializer;
import com.orionbus.service.routeinfo.controller.outbound.RouteDetailsResponse;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.cache.connection.RedisClusterConfiguration;
import org.springframework.data.cache.connection.RedisConnectionFactory;
import org.springframework.data.cache.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.cache.connection.lettuce.LettucePoolingClientConfiguration;
import org.springframework.data.cache.core.RedisTemplate;
import org.springframework.data.cache.encoder.StringRedisSerializer;

@Slf4j
@Configuration
public class RedisCacheConfig {

  @Bean
  public RedisTemplate<String, RouteDetailsResponse> seatMapRedisTemplate(
      RedisConnectionFactory cacheConnectionFactory) {
    return cacheTemplate(cacheConnectionFactory, RouteDetailsResponse.class);
  }

  @Bean
  public RedisTemplate<String, J3RouteItineraryDTO> routeItineraryRedisTemplate(
      RedisConnectionFactory cacheConnectionFactory) {
    return cacheTemplate(cacheConnectionFactory, J3RouteItineraryDTO.class);
  }

  public <T> RedisTemplate<String, T> cacheTemplate(
      RedisConnectionFactory cacheConnectionFactory, Class<T> clazz) {
    RedisTemplate<String, T> template = new RedisTemplate<>();
    template.setConnectionFactory(cacheConnectionFactory);

    var stringSerializer = new StringRedisSerializer();
    template.setKeySerializer(stringSerializer);
    template.setHashKeySerializer(stringSerializer);
    template.setValueSerializer(new CustomRedisSerializer<>(clazz));
    template.afterPropertiesSet();
    return template;
  }

  @Bean
  @ConditionalOnProperty(name = "cache.cluster.enabled", havingValue = "true")
  public RedisConnectionFactory cacheConnectionFactory(RedisProperties cacheProperties) {
    RedisClusterConfiguration cacheClusterConfig =
        new RedisClusterConfiguration()
            .clusterNode(cacheProperties.getHost(), cacheProperties.getPort());

    GenericObjectPoolConfig<?> poolConfig = new GenericObjectPoolConfig<>();
    poolConfig.setMaxTotal(cacheProperties.getMaxTotal());
    poolConfig.setMaxIdle(cacheProperties.getMaxIdle());
    poolConfig.setMinIdle(cacheProperties.getMinIdle());
    poolConfig.setMaxWait(cacheProperties.getMaxWait());
    poolConfig.setTimeBetweenEvictionRuns(cacheProperties.getEvictionRun());

    LettucePoolingClientConfiguration clientConfig =
        LettucePoolingClientConfiguration.builder()
            .commandTimeout(cacheProperties.getCommandTimeout())
            .shutdownTimeout(cacheProperties.getShutdownTimeout())
            .poolConfig(poolConfig)
            .build();

    return new LettuceConnectionFactory(cacheClusterConfig, clientConfig);
  }
}
