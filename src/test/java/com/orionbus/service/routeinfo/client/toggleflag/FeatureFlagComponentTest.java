package com.orionbus.service.routeinfo.client.toggleflag;

import static java.util.Collections.emptyMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.orionbus.feature.flag.FeatureFlag;
import com.orionbus.library.tracing.DefaultTracingKey;
import com.orionbus.library.tracing.TracingManager;
import com.orionbus.service.routeinfo.client.toggleflag.component.FeatureFlagComponent;
import com.orionbus.service.routeinfo.client.toggleflag.constants.FeatureFlagDescriptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FeatureFlagComponentTest {

  @Mock private TracingManager tracingManager;

  @Mock private FeatureFlag featureFlag;

  @InjectMocks private FeatureFlagComponent featureFlagComponent;

  @BeforeEach
  void setUp() {
    reset(tracingManager, featureFlag);
  }

  @Test
  void shouldReturnTrueWhenSeatMapCacheIsEnabled() {
    when(tracingManager.getTracingValue(DefaultTracingKey.TRANSACTION_ID))
        .thenReturn("test-transaction-id");
    when(featureFlag.isEnableByRollout(
            FeatureFlagDescriptor.ENABLES_SEATMAP_CACHE_REDIS.getFlag(),
            "test-transaction-id",
            emptyMap()))
        .thenReturn(true);
    boolean result = featureFlagComponent.isSeatMapCacheEnabled();
    assertTrue(result, "Feature flag should be enabled for seat map cached");
  }

  @Test
  void shouldReturnFalseWhenSeatMapCacheIsDisabled() {
    when(tracingManager.getTracingValue(DefaultTracingKey.TRANSACTION_ID))
        .thenReturn("test-transaction-id");
    when(featureFlag.isEnableByRollout(
            FeatureFlagDescriptor.ENABLES_SEATMAP_CACHE_REDIS.getFlag(),
            "test-transaction-id",
            emptyMap()))
        .thenReturn(false);
    boolean result = featureFlagComponent.isSeatMapCacheEnabled();
    assertFalse(result, "Feature flag should be disabled for seat map cached");
  }

  @Test
  void shouldReturnFalseWhenTransactionIdIsNull() {
    when(tracingManager.getTracingValue(DefaultTracingKey.TRANSACTION_ID)).thenReturn(null);
    boolean result = featureFlagComponent.isSeatMapCacheEnabled();
    assertFalse(result, "Feature flag should be disabled when transaction ID is null");
  }
}
