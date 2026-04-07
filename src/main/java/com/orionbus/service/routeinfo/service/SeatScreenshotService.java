package com.orionbus.service.routeinfo.service;

import com.orionbus.library.tracing.TracingKey;
import com.orionbus.library.tracing.TracingManager;
import com.orionbus.service.routeinfo.controller.outbound.RouteDetailsResponse;
import com.orionbus.service.routeinfo.channel.EventStreamMessage;
import com.orionbus.service.routeinfo.channel.EventStreamMessageService;
import com.orionbus.service.routeinfo.channel.EventStreamMessageServiceException;
import com.orionbus.service.routeinfo.channel.EventStreamSeatScreenshotMapper;
import com.orionbus.service.routeinfo.channel.TopicNotificationRequest;
import com.orionbus.service.routeinfo.channel.TopicService;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class SeatScreenshotService {

  private Logger log = LoggerFactory.getLogger(SeatScreenshotService.class);
  private final EventStreamMessageService eventStreamMessageService;
  private final TopicService channelServiceEventStream;
  private final TracingManager tracingManager;
  private final String channelArn;

  @Autowired
  public SeatScreenshotService(
      EventStreamMessageService eventStreamMessageService,
      @Qualifier("channelServiceEventStream") TopicService channelServiceEventStream,
      TracingManager tracingManager,
      @Value("${sns.seatscreenshot.eventstream.notification.channel}") String channelArn) {
    this.eventStreamMessageService = eventStreamMessageService;
    this.channelServiceEventStream = channelServiceEventStream;
    this.tracingManager = tracingManager;
    this.channelArn = channelArn;
  }

  public SeatScreenshotService(
      EventStreamMessageService eventStreamMessageService,
      @Qualifier("channelServiceEventStream") TopicService channelServiceEventStream,
      @Value("${sns.seatscreenshot.eventstream.notification.channel}") String channelArn,
      TracingManager tracingManager,
      Logger log) {
    this.eventStreamMessageService = eventStreamMessageService;
    this.channelServiceEventStream = channelServiceEventStream;
    this.channelArn = channelArn;
    this.tracingManager = tracingManager;
    this.log = log;
  }

  @Async
  public void sendAsync(
      RouteDetailsResponse routeDetailsResponse, Map<TracingKey, String> defaultTracingKeys) {
    try {
      setDefaultTracingKeys(defaultTracingKeys);
      TopicNotificationRequest<EventStreamMessage> notificationRequest =
          buildTopicNotificationRequest(routeDetailsResponse);
      channelServiceEventStream.notify(notificationRequest, channelArn);
    } catch (Exception fault) {
      log.error(fault.getMessage(), fault);
    }
  }

  private void setDefaultTracingKeys(Map<TracingKey, String> defaultTracingKeys) {
    defaultTracingKeys.forEach(tracingManager::setTracingValue);
  }

  private TopicNotificationRequest<EventStreamMessage> buildTopicNotificationRequest(
      RouteDetailsResponse routeDetailsResponse) throws EventStreamMessageServiceException {
    var eventStreamSeatScreenshot = EventStreamSeatScreenshotMapper.of(routeDetailsResponse);
    var message = eventStreamMessageService.createEventStreamMessage(eventStreamSeatScreenshot);

    return new TopicNotificationRequest<>(message, new HashMap<>());
  }
}
