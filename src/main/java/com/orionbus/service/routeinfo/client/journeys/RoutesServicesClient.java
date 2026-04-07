package com.orionbus.service.routeinfo.client.journeys;

import static com.orionbus.service.routeinfo.controller.RouteDetailsController.X_IS_CLUB_HEADER;

import com.orionbus.service.routeinfo.client.journeys.inbound.RouteScheduleDateRequest;
import com.orionbus.service.routeinfo.client.journeys.inbound.RouteScheduleRequest;
import com.orionbus.service.routeinfo.fault.RouteErrorException;
import com.orionbus.service.routeinfo.fault.RouteNotFoundException;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class RoutesServicesClient {
  private final String routeDetailsResource;
  private final String updateRouteScheduleResource;
  private final WebClient journeysWebClient;

  public RoutesServicesClient(
      @Value("${journeys.info.resource:/api/v4/journeys/{uuid}}") String routeDetailsResource,
      @Value("${journeys.update.schedule.resource:/api/v4/journeys/{uuid}/schedule}")
          String updateRouteScheduleResource,
      WebClient journeysWebClient) {
    this.routeDetailsResource = routeDetailsResource;
    this.updateRouteScheduleResource = updateRouteScheduleResource;
    this.journeysWebClient = journeysWebClient;
  }

  public RoutesResponse getRouteById(
      String uuid, Integer clientId, boolean isLowFare, boolean isClub) {
    return journeysWebClient
        .get()
        .uri(
            uriBuilder ->
                uriBuilder
                    .path(routeDetailsResource)
                    .queryParam("clientId", clientId)
                    .queryParam("isLowFare", isLowFare)
                    .build(uuid))
        .header(X_IS_CLUB_HEADER, String.valueOf(isClub))
        .retrieve()
        .onStatus(status -> status.value() == HttpStatus.NOT_FOUND.value(), this::handle404Error)
        .onStatus(HttpStatusCode::is5xxServerError, this::handle5xxError)
        .bodyToMono(RoutesResponse.class)
        .block();
  }

  public void asyncUpdateRouteScheduleById(
      String uuid, Integer clientId, LocalDateTime departure, LocalDateTime arrival) {
    RouteScheduleDateRequest departureBody =
        RouteScheduleDateRequest.builder()
            .date(departure.toLocalDate().toString())
            .time(departure.toLocalTime().toString())
            .build();
    RouteScheduleDateRequest arrivalBody =
        RouteScheduleDateRequest.builder()
            .date(arrival.toLocalDate().toString())
            .time(arrival.toLocalTime().toString())
            .build();

    RouteScheduleRequest inboundBody =
        RouteScheduleRequest.builder().departure(departureBody).arrival(arrivalBody).build();

    journeysWebClient
        .put()
        .uri(
            uriBuilder ->
                uriBuilder
                    .path(updateRouteScheduleResource)
                    .queryParam("clientId", clientId)
                    .build(uuid))
        .body(Mono.just(inboundBody), RouteScheduleRequest.class)
        .retrieve()
        .onStatus(status -> status.value() == HttpStatus.NOT_FOUND.value(), this::handle404Error)
        .onStatus(HttpStatusCode::is5xxServerError, this::handle5xxError)
        .bodyToMono(Void.class)
        .subscribe();
  }

  private Mono<Throwable> handle404Error(ClientResponse outbound) {
    return outbound
        .toBodilessEntity()
        .flatMap(body -> Mono.error(new RouteNotFoundException("Route not found on Routes service")));
  }

  private Mono<Throwable> handle5xxError(ClientResponse outbound) {
    return outbound
        .toBodilessEntity()
        .flatMap(body -> Mono.error(new RouteErrorException("Routes service failure")));
  }
}
