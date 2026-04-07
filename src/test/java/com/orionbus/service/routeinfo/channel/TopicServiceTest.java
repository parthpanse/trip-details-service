package com.orionbus.service.routeinfo.channel;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.amazonaws.services.sns.entity.MessageAttributeValue;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TopicServiceTest {
  private final String MESSAGE = "Test message";
  private final String TOPIC_ARN_NAME = "arn:aws:sns:us-east-2:334455667788:SampleTopic";
  private final String MESSAGE_DATA_TYPE = "String";
  @Mock private TopicClient channelClient;
  @Mock private ObjectMapper objectMapper;
  private TopicService channelService;

  @BeforeEach
  void setup() {
    channelService = new TopicService(channelClient, objectMapper);
  }

  @Test
  void itShouldNotifySuccessfulPublish() throws JsonProcessingException {
    TopicNotificationRequest<EventStreamMessage> channelNotificationRequest =
        createNotificationRequest();

    when(objectMapper.writeValueAsString(any())).thenReturn(MESSAGE);

    channelService.notify(channelNotificationRequest, TOPIC_ARN_NAME);

    verify(channelClient)
        .publish(MESSAGE, channelNotificationRequest.getMessageAttributes(), TOPIC_ARN_NAME);
  }

  @Test
  void itShouldNotifyJsonProcessingExceptionLogsError() throws JsonProcessingException {
    TopicNotificationRequest<EventStreamMessage> channelNotificationRequest =
        createNotificationRequest();

    when(objectMapper.writeValueAsString(any())).thenThrow(JsonProcessingException.class);

    channelService.notify(channelNotificationRequest, TOPIC_ARN_NAME);

    verify(channelClient, never())
        .publish(MESSAGE, channelNotificationRequest.getMessageAttributes(), TOPIC_ARN_NAME);
  }

  private TopicNotificationRequest<EventStreamMessage> createNotificationRequest() {
    return new TopicNotificationRequest<>(
        createEventStreamMessage(), createDefaultTransactionInfo());
  }

  private EventStreamMessage createEventStreamMessage() {
    return new EventStreamMessage(
        UUID.randomUUID().toString(),
        "signingTimestamp",
        "signature",
        "2024-01-18T19:15:03.323Z",
        "data",
        "eventSoource",
        false);
  }

  private Map<String, MessageAttributeValue> createDefaultTransactionInfo() {
    MessageAttributeValue messageAttributeValue = new MessageAttributeValue();
    messageAttributeValue.setDataType(MESSAGE_DATA_TYPE);
    messageAttributeValue.setStringValue("sampleString");

    Map<String, MessageAttributeValue> messageAttributesMap = new HashMap<>();
    messageAttributesMap.put("channelClientTest", messageAttributeValue);
    return messageAttributesMap;
  }
}
