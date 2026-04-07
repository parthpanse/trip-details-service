package com.orionbus.service.routeinfo.interceptor;

import static java.util.Objects.requireNonNull;

import com.orionbus.library.tracing.TracingManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;

@Component
public class HttpRequestOutputTracingFilter {

  private final TracingManager tracingManager;
  private final boolean enabled;

  public HttpRequestOutputTracingFilter(
      TracingManager tracingManager,
      @Value("${tracing.http.inbound.output.enabled:true}") boolean enabled) {
    this.tracingManager = requireNonNull(tracingManager);
    this.enabled = enabled;
  }

  public ExchangeFilterFunction interceptor() {
    return (clientRequest, next) -> {
      if (enabled) {
        var headers = new HttpHeaders();
        headers.putAll(clientRequest.headers());
        tracingManager.setDefaultOutputTracingValues(headers::add);
        clientRequest =
            ClientRequest.from(clientRequest)
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .build();
      }
      return next.exchange(clientRequest);
    };
  }
}
