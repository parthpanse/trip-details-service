package com.orionbus.service.routeinfo.client.nova;

import static org.springframework.http.MediaType.APPLICATION_XML;

import com.orionbus.service.routeinfo.client.nova.verify.J3RouteResponse;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteResponseError;
import com.orionbus.service.routeinfo.client.nova.provider.XmlEncoder;
import com.orionbus.service.routeinfo.client.nova.inbound.J3RouteDetailsRequest;
import com.orionbus.service.routeinfo.payload.J3RouteDetailsDTO;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryDTO;
import com.orionbus.service.routeinfo.fault.J3ErrorException;
import com.orionbus.service.routeinfo.transformer.J3RouteDetailsResponseMapper;
import com.orionbus.service.routeinfo.observing.JsonLogSerializer;
import com.orionbus.service.routeinfo.observing.entity.J3SearchMetric;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeoutException;
import javax.xml.transform.stream.StreamSource;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatusCode;
import org.springframework.lang.NonNull;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriBuilder;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;
import reactor.util.retry.RetryBackoffSpec;

@Slf4j
public class J3ServiceClient {

  private final int maxRetries;
  private final int baseDelayMillis;
  private final String serviceName;
  private final String resourceBase;
  private final String scheduleResourceBase;
  private final WebClient webClient;

  public J3ServiceClient(
      String serviceName,
      String resourceBase,
      String scheduleResourceBase,
      WebClient webClient,
      int maxRetries,
      int baseDelayMillis) {
    this.serviceName = serviceName;
    this.resourceBase = resourceBase;
    this.scheduleResourceBase = scheduleResourceBase;
    this.webClient = webClient;
    this.maxRetries = maxRetries;
    this.baseDelayMillis = baseDelayMillis;
  }

  public boolean isEqualsServiceName(String serviceName) {
    return this.serviceName.equalsIgnoreCase(serviceName);
  }

  public J3RouteItineraryDTO getRouteItinerary(
      String origin, String destination, String service, String group, String routeDate) {
    return webClient
        .get()
        .uri(
            uriBuilder ->
                uriBuilder
                    .path(scheduleResourceBase)
                    .queryParam("origin", origin)
                    .queryParam("destination", destination)
                    .queryParam("service", service)
                    .queryParam("group", group)
                    .queryParam("routeDate", routeDate)
                    .build())
        .retrieve()
        .onStatus(HttpStatusCode::is4xxClientError, outbound -> Mono.empty())
        .onStatus(HttpStatusCode::is5xxServerError, this::handle5xxError)
        .bodyToMono(J3RouteItineraryDTO.class)
        .timeout(Duration.ofSeconds(20))
        .onErrorResume(TimeoutException.class, ex -> Mono.just(new J3RouteItineraryDTO()))
        .defaultIfEmpty(new J3RouteItineraryDTO())
        .block();
  }

  public J3RouteDetailsDTO getRouteDetailsWithRetries(@NonNull J3RouteDetailsRequest inbound) {
    return webClient
        .get()
        .uri(uriBuilder -> buildRouteDetailsUri(uriBuilder, inbound))
        .accept(APPLICATION_XML)
        .retrieve()
        .onStatus(HttpStatusCode::is5xxServerError, this::handle5xxError)
        .bodyToMono(String.class)
        .retryWhen(retrySpec(MDC.getCopyOfContextMap()))
        .blockOptional()
        .map(
            xml -> {
              validateXml(xml, inbound);
              var novaRouteResponse = parseXml(xml, J3RouteResponse.class);
              return J3RouteDetailsResponseMapper.from(inbound, novaRouteResponse);
            })
        .orElseThrow(() -> new J3ErrorException("J3 outbound is null"));
  }

  private RetryBackoffSpec retrySpec(Map<String, String> mdcContext) {
    return Retry.backoff(maxRetries, Duration.ofMillis(baseDelayMillis))
        .doBeforeRetry(
            retrySignal -> {
              MDC.setContextMap(mdcContext);
              log.info(
                  "Retry attempt {}: Waiting {} milliseconds before attempting again due to error: {}",
                  retrySignal.totalRetries() + 1,
                  baseDelayMillis * (retrySignal.totalRetries() + 1),
                  retrySignal.failure().getMessage());
            })
        .doAfterRetry(
            retrySignal -> {
              MDC.setContextMap(mdcContext);
              if (retrySignal.totalRetries() + 1 == maxRetries) {
                log.error(
                    "All {} retry attempts failed. Last error: {}",
                    maxRetries,
                    retrySignal.failure().getMessage());
                throw new J3ErrorException("Max retries reached");
              }
            });
  }

  private URI buildRouteDetailsUri(UriBuilder uriBuilder, J3RouteDetailsRequest inbound) {
    return uriBuilder
        .path(resourceBase)
        .queryParam("op", "viagem")
        .queryParam("origem", inbound.getOrigin())
        .queryParam("destino", inbound.getDestination())
        .queryParam("servico", inbound.getService())
        .queryParam("data", inbound.getDate())
        .queryParam("grupo", inbound.getGroup())
        .queryParam("conexao", inbound.getConnection())
        .queryParam("clientId", inbound.getClientId())
        .queryParam("gratuity", inbound.getDiscount())
        .build();
  }

  private Mono<Throwable> handle5xxError(ClientResponse outbound) {
    return outbound
        .toBodilessEntity()
        .flatMap(body -> Mono.error(new J3ErrorException("J3 service failure")));
  }

  private void validateXml(String xml, J3RouteDetailsRequest inbound) {
    if (!StringUtils.hasText(xml)) {
      throw createAndLogException(inbound, "J3 outbound is empty");
    }

    if (xml.contains("<error")) {
      throw handleJ3ErrorXml(xml, inbound);
    }
  }

  private J3ErrorException handleJ3ErrorXml(String xml, J3RouteDetailsRequest inbound) {
    var error = parseXml(xml, J3RouteResponseError.class);
    var message = error.getMessage();
    return createAndLogException(inbound, message);
  }

  private J3ErrorException createAndLogException(J3RouteDetailsRequest inbound, String message) {
    var log =
        JsonLogSerializer.serialize(
            J3SearchMetric.builder().inbound(inbound).message(message).build());
    return new J3ErrorException(Optional.ofNullable(log).orElse(message));
  }

  private <T> T parseXml(String content, Class<T> type) {
    try {
      var jaxbContext = JAXBContext.newInstance(type);
      var unmarshaller = jaxbContext.createUnmarshaller();
      var xmlContent = XmlEncoder.UTF_8.encode(content);
      var source = new StreamSource(new ByteArrayInputStream(xmlContent.getBytes()));
      var element = unmarshaller.unmarshal(source, type);
      return element.getValue();
    } catch (JAXBException fault) {
      throw new J3ErrorException("Error parsing J3 outbound");
    }
  }
}
