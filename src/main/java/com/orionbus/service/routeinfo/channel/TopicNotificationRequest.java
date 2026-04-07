package com.orionbus.service.routeinfo.channel;

import com.amazonaws.services.sns.entity.MessageAttributeValue;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TopicNotificationRequest<T> {
  private final T data;
  private final Map<String, MessageAttributeValue> messageAttributes;
}
