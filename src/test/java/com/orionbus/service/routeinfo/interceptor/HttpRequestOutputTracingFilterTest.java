package com.orionbus.service.routeinfo.interceptor;

import static org.apache.commons.lang3.StringUtils.EMPTY;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.http.HttpMethod.GET;

import com.orionbus.library.tracing.TracingManager;
import java.net.URI;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
class HttpRequestOutputTracingFilterTest {
  private static TracingManager tracingManager;
  private static HttpHeaders httpHeaders;
  private static ClientRequest clientRequest;
  private static HttpRequestOutputTracingFilter httpRequestOutputTracingFilter;

  @BeforeAll
  public static void httpRequestOutputTracingFilterTest() {
    httpHeaders = new HttpHeaders();
    httpHeaders.add("Header1", "Value1");
    httpHeaders.add("Header2", "Value2");

    clientRequest =
        ClientRequest.create(GET, URI.create(EMPTY))
            .headers(headers -> headers.putAll(httpHeaders))
            .build();

    tracingManager = mock(TracingManager.class);

    httpRequestOutputTracingFilter = new HttpRequestOutputTracingFilter(tracingManager, true);
  }

  @Test
  void itShouldSetDefaultOutputTracingValuesWhenIsEnabled() {
    doNothing().when(tracingManager).setDefaultOutputTracingValues(any());

    ExchangeFilterFunction interceptorFunction = httpRequestOutputTracingFilter.interceptor();
    ExchangeFunction nextExchangeFunction = inbound -> Mono.empty();
    interceptorFunction.interceptor(clientRequest, nextExchangeFunction).block();

    verify(tracingManager).setDefaultOutputTracingValues(any());
  }

  @Test
  void itShouldNotSetDefaultOutputTracingValuesWhenIsPersonWithDisability() {
    HttpRequestOutputTracingFilter personWithDisabilityFilter =
        new HttpRequestOutputTracingFilter(tracingManager, false);

    ExchangeFilterFunction interceptorFunction = personWithDisabilityFilter.interceptor();
    ExchangeFunction nextExchangeFunction = inbound -> Mono.empty();
    interceptorFunction.interceptor(clientRequest, nextExchangeFunction).block();

    verify(tracingManager, never()).setDefaultOutputTracingValues(any());
  }
}
