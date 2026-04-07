package com.orionbus.service.routeinfo.channel;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.amazonaws.AmazonClientException;
import com.amazonaws.services.sns.AmazonSNSAsync;
import com.amazonaws.services.sns.entity.MessageAttributeValue;
import com.amazonaws.services.sns.entity.PublishRequest;
import com.orionbus.library.tracing.TracingManager;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TopicClientTest {
  private final String MESSAGE = "Test message";
  private final String TOPIC_ARN_NAME = "arn:aws:sns:us-east-2:334455667788:SampleTopic";
  private final String TOPIC_ERROR = "Topic Error";
  private AmazonSNSAsync amazonSNSAsync;
  private TopicClient channelClient;

  @BeforeEach
  public void setup() {
    this.amazonSNSAsync = mock(AmazonSNSAsync.class);
    TracingManager tracingManager = mock(TracingManager.class);
    this.channelClient = new TopicClient(amazonSNSAsync, tracingManager);
  }

  @Test
  void itShouldSuccessfullyPostAMessageInTheTopic() {
    Map<String, MessageAttributeValue> messageAttributes = createMessageAttributeMap();

    PublishRequest expectedPublishRequest = createPublishRequest(messageAttributes);

    channelClient.publish(MESSAGE, messageAttributes, TOPIC_ARN_NAME);

    verify(amazonSNSAsync).publish(expectedPublishRequest);
  }

  @Test
  void itShouldSuccessfullyPostAMessageInTheTopicWithTransactionInformation() {
    TracingManager tracingManager = mock(TracingManager.class);
    this.channelClient = new TopicClient(amazonSNSAsync, tracingManager);
    when(tracingManager.getTracingValue(any())).thenReturn("transactionId");
    Map<String, MessageAttributeValue> messageAttributes = createMessageAttributeMap();
    PublishRequest expectedPublishRequest = createPublishRequest(messageAttributes);
    channelClient.publish(MESSAGE, messageAttributes, TOPIC_ARN_NAME);
    verify(amazonSNSAsync).publish(expectedPublishRequest);
  }

  @Test
  void itShouldReturnAmazonClientExceptionWhenItFailsToPublishTheMessage() {
    Map<String, MessageAttributeValue> messageAttributes = createMessageAttributeMap();

    PublishRequest expectedPublishRequest = createPublishRequest(messageAttributes);

    when(amazonSNSAsync.publish(expectedPublishRequest))
        .thenThrow(new AmazonClientException(TOPIC_ERROR));

    TopicException fault =
        assertThrows(
            TopicException.class,
            () -> channelClient.publish(MESSAGE, messageAttributes, TOPIC_ARN_NAME),
            TOPIC_ERROR);

    assertTrue(fault.getMessage().contains("Error when publishing message to channel"));
  }

  private PublishRequest createPublishRequest(
      Map<String, MessageAttributeValue> messageAttributes) {
    return new PublishRequest()
        .withMessage(MESSAGE)
        .withTopicArn(TOPIC_ARN_NAME)
        .withMessageAttributes(messageAttributes);
  }

  private Map<String, MessageAttributeValue> createMessageAttributeMap() {
    MessageAttributeValue messageAttributeValue = new MessageAttributeValue();
    messageAttributeValue.setDataType("String");
    messageAttributeValue.setStringValue("sampleString");

    Map<String, MessageAttributeValue> messageAttributesMap = new HashMap<>();
    messageAttributesMap.put("channelClientTest", messageAttributeValue);
    return messageAttributesMap;
  }
}
