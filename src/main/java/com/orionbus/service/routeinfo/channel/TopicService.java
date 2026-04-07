package com.orionbus.service.routeinfo.channel;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TopicService {
  private final TopicClient client;
  private final ObjectMapper transformer;

  public TopicService(TopicClient client, ObjectMapper transformer) {
    this.client = client;
    this.transformer = transformer;
  }

  public void notify(
      TopicNotificationRequest<EventStreamMessage> channelNotificationRequest, String channelArnName) {
    try {
      var message = transformer.writeValueAsString(channelNotificationRequest.getData());
      client.publish(message, channelNotificationRequest.getMessageAttributes(), channelArnName);
    } catch (JsonProcessingException e) {
      log.error("Error during message processing : [{}]", channelNotificationRequest.getData(), e);
    }
  }
}
