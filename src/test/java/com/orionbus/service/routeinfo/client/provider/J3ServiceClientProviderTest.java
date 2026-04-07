package com.orionbus.service.routeinfo.client.provider;

import static java.util.Collections.singletonList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orionbus.service.routeinfo.client.nova.J3ServiceClient;
import com.orionbus.service.routeinfo.client.nova.provider.J3ServiceClientProvider;
import com.orionbus.service.routeinfo.fault.J3ServiceClientNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class J3ServiceClientProviderTest {

  private static final String VALID_SERVICE_NAME = "VALID_SERVICE_NAME";
  private static final String INVALID_SERVICE_NAME = "INVALID_SERVICE_NAME";

  private final J3ServiceClient novaServiceClient =
      new J3ServiceClient(VALID_SERVICE_NAME, null, null, null, 1, 10);

  private J3ServiceClientProvider novaServiceClientProvider;

  @BeforeEach
  void setUp() {
    novaServiceClientProvider = new J3ServiceClientProvider(singletonList(novaServiceClient));
  }

  @Test
  void itShouldRetrieveAJ3ServiceClientWithAValidServiceName() {
    J3ServiceClient novaServiceClient =
        novaServiceClientProvider.getJ3ServiceClient(VALID_SERVICE_NAME);

    assertNotNull(novaServiceClient);
    assertTrue(novaServiceClient.isEqualsServiceName(VALID_SERVICE_NAME));
  }

  @Test
  void itShouldThrowExceptionWhenTryToRetrieveAJ3ServiceClientWithAnInvalidServiceName() {
    J3ServiceClientNotFoundException novaServiceClientNotFoundException =
        assertThrows(
            J3ServiceClientNotFoundException.class,
            () -> novaServiceClientProvider.getJ3ServiceClient(INVALID_SERVICE_NAME));

    assertEquals("J3 Service Client not found", novaServiceClientNotFoundException.getMessage());
  }
}
