package com.orionbus.service.routeinfo.channel;

import static com.orionbus.library.tracing.DefaultTracingKey.CUSTOMER_SESSION_ID;
import static com.orionbus.library.tracing.DefaultTracingKey.DEBUG_TRACING_ID;
import static com.orionbus.library.tracing.DefaultTracingKey.TRANSACTION_ID;

import com.amazonaws.AmazonClientException;
import com.amazonaws.arn.Arn;
import com.amazonaws.services.sns.AmazonSNSAsync;
import com.amazonaws.services.sns.entity.MessageAttributeValue;
import com.amazonaws.services.sns.entity.PublishRequest;
import com.orionbus.library.tracing.TracingKey;
import com.orionbus.library.tracing.TracingManager;
import java.util.HashMap;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;

public class TopicClient {
  private final AmazonSNSAsync client;
  private final TracingManager tracingManager;

  public TopicClient(AmazonSNSAsync client, TracingManager tracingManager) {
    this.client = client;
    this.tracingManager = tracingManager;
  }

  public void publish(
      String message, Map<String, MessageAttributeValue> messageAttributes, String channelArnName)
      throws TopicException {
    var channelArn = Arn.fromString(channelArnName);

    try {
      messageAttributes.putAll(addDefaultTransactionInformation());
      var publishRequest = createPublishRequest(message, messageAttributes, channelArnName);
      client.publish(publishRequest);
    } catch (AmazonClientException e) {
      var errorMessage =
          String.format(
              "Error when publishing message to channel [%s]. Message content: [%s]",
              channelArn.getResourceAsString(), message);
      throw new TopicException(errorMessage, e);
    }
  }

  private Map<String, MessageAttributeValue> addDefaultTransactionInformation() {
    Map<String, MessageAttributeValue> messageAttributes = new HashMap<>();

    messageAttributes.putAll(createTransactionInformation(TRANSACTION_ID));
    messageAttributes.putAll(createTransactionInformation(CUSTOMER_SESSION_ID));
    messageAttributes.putAll(createTransactionInformation(DEBUG_TRACING_ID));

    return messageAttributes;
  }

  private Map<String, MessageAttributeValue> createTransactionInformation(TracingKey tracingKey) {
    Map<String, MessageAttributeValue> messageAttribute = new HashMap<>();

    var transactionInformation = tracingManager.getTracingValue(tracingKey);
    if (!StringUtils.isEmpty(transactionInformation)) {
      var value = createMessageAttributeValue(transactionInformation);
      messageAttribute.put(tracingKey.getKey(), value);
      messageAttribute.put(StringUtils.lowerCase(tracingKey.getKey()), value);
    }
    return messageAttribute;
  }

  private MessageAttributeValue createMessageAttributeValue(String value) {
    var messageAttributeValue = new MessageAttributeValue();
    messageAttributeValue.setDataType("String");
    messageAttributeValue.setStringValue(value);

    return messageAttributeValue;
  }

  private PublishRequest createPublishRequest(
      String message, Map<String, MessageAttributeValue> messageAttributes, String channelArn) {
    return new PublishRequest()
        .withMessage(message)
        .withTopicArn(channelArn)
        .withMessageAttributes(messageAttributes);
  }
}
