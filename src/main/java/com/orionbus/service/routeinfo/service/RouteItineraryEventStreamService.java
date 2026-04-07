package com.orionbus.service.routeinfo.service;

import static java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME;

import com.orionbus.service.routeinfo.channel.EventStreamConfig;
import com.orionbus.service.routeinfo.channel.EventStreamItineraryScreenshot;
import com.orionbus.service.routeinfo.channel.EventStreamMessage;
import com.orionbus.service.routeinfo.channel.TopicNotificationRequest;
import com.orionbus.service.routeinfo.channel.TopicService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
public class RouteItineraryEventStreamService {

  private final EventStreamConfig eventStreamConfig;
  private final TopicService channelService;

  private final ObjectMapper objectMapper;

  @Value("${sns.schedulescreenshot.eventstream.notification.channel}")
  private String channelArn;

  @Async
  public void send(EventStreamItineraryScreenshot event) {
    try {
      EventStreamMessage message = createTopicMessage(objectMapper.writeValueAsString(event));
      var channelRequest = new TopicNotificationRequest<>(message, new HashMap<>());
      channelService.notify(channelRequest, channelArn);
    } catch (Exception fault) {
      log.error(
          "Failed to publish schedule event to the channel. Exception: {}",
          fault.getMessage(),
          fault);
    }
  }

  private EventStreamMessage createTopicMessage(String data) {
    return new EventStreamMessage.Builder()
        .id(UUID.randomUUID().toString())
        .data(data)
        .signingTimestamp(LocalDateTime.now().format(ISO_LOCAL_DATE_TIME))
        .signature(DigestUtils.sha256Hex(data))
        .prod(eventStreamConfig.isLive())
        .eventSource(eventStreamConfig.getEventItineraryScreenshotName())
        .timestamp(LocalDateTime.now().format(ISO_LOCAL_DATE_TIME))
        .build();
  }
}
