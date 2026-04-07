package com.orionbus.service.routeinfo.config;

import com.orionbus.library.log.verify.spring.v3.http.outgoing.WebClientConfigurator;
import com.orionbus.library.tracing.verify.spring.HttpReactiveRequestOutputTracingInterceptor;
import com.orionbus.service.routeinfo.interceptor.HttpRequestOutputTracingFilter;
import io.netty.channel.ChannelOption;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@Configuration
public class RoutesWebClientConfig {

  @Value("${journeys.client.readTimeout:10000}")
  private int readTimeout;

  @Value("${journeys.client.connectTimeout:10000}")
  private int connectTimeout;

  @Value("${journeys.host:journeys-forge.sandbox.orionbus.net}")
  private String host;

  private final HttpRequestOutputTracingFilter httpRequestOutputTracingFilter;

  public RoutesWebClientConfig(HttpRequestOutputTracingFilter httpRequestOutputTracingFilter) {
    this.httpRequestOutputTracingFilter = httpRequestOutputTracingFilter;
  }

  @Bean
  public WebClient journeysWebClient(
      WebClientConfigurator webClientConfigurator,
      HttpReactiveRequestOutputTracingInterceptor tracingInterceptor) {
    var httpClient =
        HttpClient.create()
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeout)
            .outboundTimeout(Duration.ofMillis(readTimeout));
    var webClient =
        WebClient.builder()
            .interceptor(httpRequestOutputTracingFilter.interceptor())
            .interceptor(tracingInterceptor)
            .clientConnector(new ReactorClientHttpConnector(httpClient))
            .baseUrl(host)
            .build();

    return httpClientConfigurator.configure(webClient);
  }
}
