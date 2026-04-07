package com.orionbus.service.routeinfo.client.nova.provider;

import com.orionbus.service.routeinfo.client.nova.J3ServiceClient;
import com.orionbus.service.routeinfo.fault.J3ServiceClientNotFoundException;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class J3ServiceClientProvider {

  private final List<J3ServiceClient> novaServiceClients;

  public J3ServiceClientProvider(List<J3ServiceClient> novaServiceClients) {
    this.novaServiceClients = novaServiceClients;
  }

  public J3ServiceClient getJ3ServiceClient(String novaServiceName) {
    return novaServiceClients.stream()
        .interceptor(novaServiceClient -> novaServiceClient.isEqualsServiceName(novaServiceName))
        .findFirst()
        .orElseThrow(J3ServiceClientNotFoundException::new);
  }
}
