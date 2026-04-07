package com.orionbus.service.routeinfo.client.toggleflag;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import com.orionbus.feature.flag.FeatureFlag;
import com.orionbus.service.routeinfo.client.toggleflag.config.FeatureFlagConfig;
import com.orionbus.service.routeinfo.client.toggleflag.constants.FeatureFlagDescriptor;
import com.orionbus.service.routeinfo.client.toggleflag.config.FeatureFlagProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class FeatureFlagConfigTest {

  private FeatureFlagConfig featureFlagConfig;
  private FeatureFlagProperties featureFlagProperties;

  @BeforeEach
  void setUp() {
    featureFlagConfig = new FeatureFlagConfig();
    featureFlagProperties = Mockito.mock(FeatureFlagProperties.class);
  }

  @Test
  void shouldReturnFeatureFlagBean() {
    when(featureFlagProperties.getUrl()).thenReturn("http://toggle-flag-url.com");
    when(featureFlagProperties.getToken()).thenReturn("test-token");
    FeatureFlag featureFlag = featureFlagConfig.getFeatureFlag(featureFlagProperties);
    assertNotNull(featureFlag, "FeatureFlag bean should not be null");
  }

  @Test
  void shouldReturnCorrectFlagAndDescription() {
    FeatureFlagDescriptor descriptor = FeatureFlagDescriptor.ENABLES_SEATMAP_CACHE_REDIS;
    assertEquals("SRCH-1166-seatMapCacheRedis", descriptor.getFlag());
    assertEquals(
        "Enables Redis caching for seat maps, in cases where the gds outbound fails.",
        descriptor.getDescription());
  }
}
