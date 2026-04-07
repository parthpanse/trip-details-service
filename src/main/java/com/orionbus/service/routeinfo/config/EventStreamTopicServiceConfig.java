package com.orionbus.service.routeinfo.config;

import static com.amazonaws.regions.Regions.US_EAST_1;
import static com.amazonaws.regions.Regions.fromName;
import static org.apache.commons.lang3.StringUtils.isBlank;

import com.amazonaws.regions.Regions;
import com.amazonaws.services.sns.AmazonSNSAsyncClientBuilder;
import com.orionbus.library.tracing.TracingManager;
import com.orionbus.service.routeinfo.channel.TopicClient;
import com.orionbus.service.routeinfo.channel.TopicService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@Configuration
public class EventStreamTopicServiceConfig {
  private final String awsRegion;
  private final ObjectMapper objectMapper;
  private final TracingManager tracingManager;

  public EventStreamTopicServiceConfig(
      @Value("${aws.region:}") String awsRegion,
      ObjectMapper objectMapper,
      TracingManager tracingManager) {
    this.awsRegion = awsRegion;
    this.objectMapper = objectMapper;
    this.tracingManager = tracingManager;
  }

  @Bean
  @Qualifier("channelServiceEventStream")
  public TopicService channelServiceEventStream() {
    var snsClientBuilder = snsClientBuilder();
    var client = new TopicClient(snsClientBuilder.build(), tracingManager);
    return new TopicService(client, objectMapper);
  }

  private AmazonSNSAsyncClientBuilder snsClientBuilder() {
    return AmazonSNSAsyncClientBuilder.standard().withRegion(getRegion());
  }

  private Regions getRegion() {
    return isBlank(awsRegion) ? US_EAST_1 : fromName(awsRegion);
  }
}
