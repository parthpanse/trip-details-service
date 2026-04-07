package com.orionbus.service.routeinfo.config;

import static io.netty.channel.ChannelOption.CONNECT_TIMEOUT_MILLIS;

import com.orionbus.library.log.verify.spring.v3.http.outgoing.WebClientConfigurator;
import com.orionbus.library.tracing.verify.spring.HttpReactiveRequestOutputTracingInterceptor;
import com.orionbus.service.routeinfo.client.nova.J3ServiceClient;
import com.orionbus.service.routeinfo.interceptor.HttpRequestOutputTracingFilter;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.http.codec.xml.Jaxb2XmlDecoder;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@Configuration
public class J3Config {

  private static final int MAX_RETRIES = 3;
  private static final int BASE_DELAY_MILLIS = 2000;
  private static final String J3_SERVICE_NAME = "booking_engine_nova";
  private static final String J3_WHITE_LABEL_SERVICE_NAME = "booking_engine_nova_whitelabel";
  private static final String J3_GUANABARA_SERVICE_NAME = "booking_engine_nova_guanabara";

  @Value("${nova.client.base-url}")
  private String novaClientBaseUrl;

  @Value("${nova.client.resource.base}")
  private String novaClientResourceBase;

  @Value("${nova.client.schedule.resource.base}")
  private String novaClientItineraryResourceBase;

  @Value("${nova.client.connection.timeout}")
  private int novaClientConnectionTimeout;

  @Value("${nova.client.read.timeout}")
  private int novaClientReadTimeout;

  @Value("${nova.client.username}")
  private String novaClientUsername;

  @Value("${nova.client.password}")
  private String novaClientPassword;

  @Value("${nova-whitelabel.client.base-url}")
  private String novaWhiteLabelClientBaseUrl;

  @Value("${nova-whitelabel.client.resource.base}")
  private String novaWhiteLabelClientResourceBase;

  @Value("${nova-whitelabel.client.schedule.resource.base}")
  private String novaWhitelabelClientItineraryResourceBase;

  @Value("${nova-privatelabel.client.connection.timeout}")
  private int novaWhiteLabelClientConnectionTimeout;

  @Value("${nova-whitelabel.client.read.timeout}")
  private int novaWhiteLabelClientReadTimeout;

  @Value("${nova-whitelabel.client.username}")
  private String novaWhiteLabelClientUsername;

  @Value("${nova-whitelabel.client.password}")
  private String novaWhiteLabelClientPassword;

  @Value("${nova-guanabara.client.base-url}")
  private String novaGuanabaraClientBaseUrl;

  @Value("${nova-guanabara.client.resource.base}")
  private String novaGuanabaraClientResourceBase;

  @Value("${nova-guanabara.client.schedule.resource.base}")
  private String novaGuanabaraClientItineraryResourceBase;

  @Value("${nova-meridian.client.connection.timeout}")
  private int novaGuanabaraClientConnectionTimeout;

  @Value("${nova-guanabara.client.read.timeout}")
  private int novaGuanabaraClientReadTimeout;

  @Value("${nova-guanabara.client.username}")
  private String novaGuanabaraClientUsername;

  @Value("${nova-guanabara.client.password}")
  private String novaGuanabaraClientPassword;

  private final DigestJ3AuthFilter digestJ3AuthFIlter;

  private final HttpRequestOutputTracingFilter httpRequestOutputTracingFilter;

  public J3Config(
      HttpRequestOutputTracingFilter httpRequestOutputTracingFilter,
      DigestJ3AuthFilter digestJ3AuthFIlter) {
    this.httpRequestOutputTracingFilter = httpRequestOutputTracingFilter;
    this.digestJ3AuthFIlter = digestJ3AuthFIlter;
  }

  @Bean
  public J3ServiceClient novaServiceClient(
      WebClientConfigurator webClientConfigurator,
      HttpReactiveRequestOutputTracingInterceptor tracingInterceptor) {
    var clientHttpConnector =
        buildReactorClientHttpConnector(novaClientConnectionTimeout, novaClientReadTimeout);
    var webClient =
        WebClient.builder()
            .interceptor(httpRequestOutputTracingFilter.interceptor())
            .interceptor(digestJ3AuthFIlter)
            .interceptor(tracingInterceptor)
            .baseUrl(novaClientBaseUrl)
            .clientConnector(clientHttpConnector)
            .exchangeStrategies(buildExchangeStrategies())
            .build();

    var configuredWebClient = httpClientConfigurator.configure(webClient);

    return new J3ServiceClient(
        J3_SERVICE_NAME,
        novaClientResourceBase,
        novaClientItineraryResourceBase,
        configuredWebClient,
        MAX_RETRIES,
        BASE_DELAY_MILLIS);
  }

  @Bean
  public J3ServiceClient novaWhiteLabelServiceClient(
      WebClientConfigurator webClientConfigurator,
      HttpReactiveRequestOutputTracingInterceptor tracingInterceptor) {
    var clientHttpConnector =
        buildReactorClientHttpConnector(
            novaWhiteLabelClientConnectionTimeout, novaWhiteLabelClientReadTimeout);
    var webClient =
        WebClient.builder()
            .interceptor(httpRequestOutputTracingFilter.interceptor())
            .interceptor(digestJ3AuthFIlter)
            .interceptor(tracingInterceptor)
            .baseUrl(novaWhiteLabelClientBaseUrl)
            .clientConnector(clientHttpConnector)
            .exchangeStrategies(buildExchangeStrategies())
            .build();

    var configuredWebClient = httpClientConfigurator.configure(webClient);

    return new J3ServiceClient(
        J3_WHITE_LABEL_SERVICE_NAME,
        novaWhiteLabelClientResourceBase,
        novaWhitelabelClientItineraryResourceBase,
        configuredWebClient,
        MAX_RETRIES,
        BASE_DELAY_MILLIS);
  }

  @Bean
  public J3ServiceClient novaGuanabaraServiceClient(
      WebClientConfigurator webClientConfigurator,
      HttpReactiveRequestOutputTracingInterceptor tracingInterceptor) {
    var clientHttpConnector =
        buildReactorClientHttpConnector(
            novaGuanabaraClientConnectionTimeout, novaGuanabaraClientReadTimeout);
    var webClient =
        WebClient.builder()
            .interceptor(httpRequestOutputTracingFilter.interceptor())
            .interceptor(digestJ3AuthFIlter)
            .interceptor(tracingInterceptor)
            .baseUrl(novaGuanabaraClientBaseUrl)
            .clientConnector(clientHttpConnector)
            .exchangeStrategies(buildExchangeStrategies())
            .build();

    var configuredWebClient = httpClientConfigurator.configure(webClient);

    return new J3ServiceClient(
        J3_GUANABARA_SERVICE_NAME,
        novaGuanabaraClientResourceBase,
        novaGuanabaraClientItineraryResourceBase,
        configuredWebClient,
        MAX_RETRIES,
        BASE_DELAY_MILLIS);
  }

  private ReactorClientHttpConnector buildReactorClientHttpConnector(
      int connectionTimeout, int readTimeout) {
    return new ReactorClientHttpConnector(buildHttpClient(connectionTimeout, readTimeout));
  }

  private HttpClient buildHttpClient(int connectionTimeout, int readTimeout) {
    return HttpClient.create()
        .option(CONNECT_TIMEOUT_MILLIS, connectionTimeout)
        .outboundTimeout(Duration.ofMillis(readTimeout));
  }

  private ExchangeStrategies buildExchangeStrategies() {
    return ExchangeStrategies.builder()
        .codecs(configurer -> configurer.defaultCodecs().jaxb2Decoder(new Jaxb2XmlDecoder()))
        .build();
  }
}
