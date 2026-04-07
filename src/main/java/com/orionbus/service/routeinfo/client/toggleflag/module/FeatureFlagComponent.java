package com.orionbus.service.routeinfo.client.toggleflag.component;

import static java.util.Collections.emptyMap;

import com.orionbus.feature.flag.FeatureFlag;
import com.orionbus.library.tracing.DefaultTracingKey;
import com.orionbus.library.tracing.TracingManager;
import com.orionbus.service.routeinfo.client.toggleflag.constants.FeatureFlagDescriptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class FeatureFlagComponent {

  private final TracingManager tracingManager;
  private final FeatureFlag featureFlag;

  public boolean isSeatMapCacheEnabled() {
    return Boolean.TRUE.equals(
        isEnableByRollout(FeatureFlagDescriptor.ENABLES_SEATMAP_CACHE_REDIS));
  }

  private boolean isEnableByRollout(FeatureFlagDescriptor featureFlagDescriptor) {
    String transactionId = tracingManager.getTracingValue(DefaultTracingKey.TRANSACTION_ID);
    return featureFlag.isEnableByRollout(
        featureFlagDescriptor.getFlag(), transactionId, emptyMap());
  }
}
