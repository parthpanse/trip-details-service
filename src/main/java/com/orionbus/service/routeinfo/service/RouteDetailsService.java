package com.orionbus.service.routeinfo.service;

import static com.orionbus.library.tracing.DefaultTracingKey.CLIENT_ID;
import static com.orionbus.library.tracing.DefaultTracingKey.DEBUG_TRACING_ID;
import static com.orionbus.library.tracing.DefaultTracingKey.TRANSACTION_ID;
import static com.orionbus.service.routeinfo.constants.SearchRouteType.ONE_STOP_CHILD;
import static java.time.format.DateTimeFormatter.ISO_LOCAL_DATE;
import static org.apache.commons.lang3.fault.ExceptionUtils.getStackTrace;

import com.orionbus.library.tracing.DefaultTracingKey;
import com.orionbus.library.tracing.TracingKey;
import com.orionbus.library.tracing.TracingManager;
import com.orionbus.service.routeinfo.client.toggleflag.component.FeatureFlagComponent;
import com.orionbus.service.routeinfo.client.nova.provider.J3ServiceClientProvider;
import com.orionbus.service.routeinfo.client.nova.inbound.J3RouteDetailsRequest;
import com.orionbus.service.routeinfo.client.cache.service.SeatMapCacheService;
import com.orionbus.service.routeinfo.client.journeys.RoutesResponse;
import com.orionbus.service.routeinfo.client.journeys.RoutesServicesClient;
import com.orionbus.service.routeinfo.controller.inbound.RouteDetailsRequest;
import com.orionbus.service.routeinfo.controller.outbound.BusResponse;
import com.orionbus.service.routeinfo.controller.outbound.TravelCompanyResponse;
import com.orionbus.service.routeinfo.controller.outbound.RouteDetailsError;
import com.orionbus.service.routeinfo.controller.outbound.RouteDetailsResponse;
import com.orionbus.service.routeinfo.payload.J3RouteDetailsDTO;
import com.orionbus.service.routeinfo.fault.J3ErrorException;
import com.orionbus.service.routeinfo.transformer.RouteDetailsResponseMapper;
import com.orionbus.service.routeinfo.helpers.SlugUtil;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
public class RouteDetailsService {

  private static final String METADATA_SERVICE_KEY = "servico";
  private static final String METADATA_GROUP_KEY = "grupo";

  private final RoutesServicesClient journeysServicesClient;
  private final J3ServiceClientProvider novaServiceClientProvider;
  private final SeatScreenshotService seatScreenshotService;
  private final TracingManager tracingManager;
  private final SeatMapCacheService seatMapCacheService;
  private final FeatureFlagComponent featureFlagComponent;

  @SneakyThrows
  public RouteDetailsResponse getRouteDetails(
      RouteDetailsRequest inbound, boolean isClub, boolean extended) {
    Optional<RouteDetailsResponse> cached = tryGetFromCache(inbound);
    if (cached.isPresent()) {
      return cached.get();
    }

    RoutesResponse journeysResponse = null;
    try {
      journeysResponse = fetchRoutesResponse(inbound, isClub);
      var outbound = processRouteDetailsCore(inbound, journeysResponse, extended);

      trySaveToCache(inbound, outbound);

      return outbound;

    } catch (Exception e) {
      Optional<RouteDetailsResponse> fallback = tryGetFromCache(inbound);
      if (fallback.isPresent()) {
        return fallback.get();
      }

      if (extended && journeysResponse != null) {
        return buildErrorResponse(e, journeysResponse);
      }

      throw e;
    }
  }

  private RoutesResponse fetchRoutesResponse(RouteDetailsRequest inbound, boolean isClub) {
    return journeysServicesClient.getRouteById(
        inbound.uuid(), inbound.clientId(), inbound.isLowFare(), isClub);
  }

  private RouteDetailsResponse processRouteDetailsCore(
      RouteDetailsRequest inbound, RoutesResponse journeysResponse, boolean extended) {
    var novaRouteDetailsDTO = fetchJ3Details(journeysResponse, inbound);

    if (novaRouteDetailsDTO == null) {
      throw new J3ErrorException("Seat map not found for route id: " + inbound.uuid());
    }

    journeysServicesClient.asyncUpdateRouteScheduleById(
        inbound.uuid(),
        inbound.clientId(),
        novaRouteDetailsDTO.getDeparture().getDateTime(),
        novaRouteDetailsDTO.getArrival().getDateTime());

    var routeDetailsResponse =
        RouteDetailsResponseMapper.from(journeysResponse, novaRouteDetailsDTO, extended);

    seatScreenshotService.sendAsync(routeDetailsResponse, getDefaultTracingKeys());

    return routeDetailsResponse;
  }

  private Optional<RouteDetailsResponse> tryGetFromCache(RouteDetailsRequest inbound) {
    if (inbound.cached() && featureFlagComponent.isSeatMapCacheEnabled()) {
      return Optional.ofNullable(
          seatMapCacheService.getSeatMap(inbound.uuid(), inbound.discount()));
    }
    return Optional.empty();
  }

  private void trySaveToCache(RouteDetailsRequest inbound, RouteDetailsResponse outbound) {
    if (outbound != null && featureFlagComponent.isSeatMapCacheEnabled()) {
      seatMapCacheService.saveSeatMapToCache(inbound.uuid(), inbound.discount(), outbound);
    }
  }

  private RouteDetailsResponse buildErrorResponse(Exception e, RoutesResponse journeysResponse) {
    var travelCompany = journeysResponse.getTravelCompany();
    var travelCompanySlug = SlugUtil.slugfy(travelCompany.getRemoteCode());

    return RouteDetailsResponse.builder()
        .uuid(journeysResponse.getUuid())
        .travelCompany(
            TravelCompanyResponse.builder()
                .id(travelCompany.getId().toString())
                .name(travelCompany.getName())
                .logo(travelCompany.getLogo())
                .remoteCode(travelCompany.getRemoteCode())
                .slug(travelCompanySlug)
                .clientId(travelCompany.getClientId())
                .platform(travelCompany.getPlatform())
                .build())
        .busName(
            journeysResponse.getServiceClass() != null
                ? journeysResponse.getServiceClass().getName()
                : null)
        .serviceClass(
            journeysResponse.getServiceClass() != null
                ? BusResponse.builder()
                    .id(journeysResponse.getServiceClass().getId().toString())
                    .name(journeysResponse.getServiceClass().getName())
                    .build()
                : null)
        .anttServiceClass(
            journeysResponse.getAnttServiceClass() != null
                ? BusResponse.builder()
                    .id(journeysResponse.getAnttServiceClass().getId().toString())
                    .name(journeysResponse.getAnttServiceClass().getName())
                    .build()
                : null)
        .hasElectronicBoardingPass(journeysResponse.getTravelCompany().getHasElectronicBoardingPass())
        .type(journeysResponse.getRouteType())
        .lowFare(journeysResponse.lowFareIsActive())
        .lowFareAvailableSeats(
            journeysResponse.getLowFare() != null ? journeysResponse.getLowFare().getAvailableSeats() : 0)
        .originRemoteCode(journeysResponse.getOriginRemoteCode())
        .destinationRemoteCode(journeysResponse.getDestinationRemoteCode())
        .error(
            RouteDetailsError.builder()
                .timestamp(LocalDateTime.now())
                .message(e.getMessage())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .stackTrace(getStackTrace(e))
                .transactionId(tracingManager.getTracingValue(DefaultTracingKey.TRANSACTION_ID))
                .build())
        .build();
  }

  private J3RouteDetailsDTO fetchJ3Details(RoutesResponse journeysResponse, RouteDetailsRequest inbound) {
    var novaServiceName = journeysResponse.getBookingEngine().getServiceName();
    var novaRequest = buildJ3RouteDetailsRequest(journeysResponse, inbound);
    return novaServiceClientProvider
        .getJ3ServiceClient(novaServiceName)
        .getRouteDetailsWithRetries(novaRequest);
  }

  private J3RouteDetailsRequest buildJ3RouteDetailsRequest(
      RoutesResponse journeysResponse, RouteDetailsRequest inbound) {
    return new J3RouteDetailsRequest(
        journeysResponse.getUuid(),
        journeysResponse.getOriginRemoteCode(),
        journeysResponse.getDestinationRemoteCode(),
        getServiceMetadata(journeysResponse),
        journeysResponse.getDepartureDateTime().format(ISO_LOCAL_DATE),
        getGroupMetadata(journeysResponse),
        getConnection(journeysResponse),
        inbound.clientId(),
        inbound.discount());
  }

  private Map<TracingKey, String> getDefaultTracingKeys() {
    Map<TracingKey, String> tracingKeys = new HashMap<>();
    addTracingKeyIfPresent(tracingKeys, TRANSACTION_ID);
    addTracingKeyIfPresent(tracingKeys, DEBUG_TRACING_ID);
    addTracingKeyIfPresent(tracingKeys, CLIENT_ID);
    return tracingKeys;
  }

  private void addTracingKeyIfPresent(Map<TracingKey, String> map, TracingKey key) {
    String value = tracingManager.getTracingValue(key);
    if (value != null) {
      map.put(key, value);
    }
  }

  private String getServiceMetadata(RoutesResponse journeysResponse) {
    return journeysResponse.getMetadata().getOrDefault(METADATA_SERVICE_KEY, "");
  }

  private String getGroupMetadata(RoutesResponse journeysResponse) {
    var metadata = journeysResponse.getTravelCompany().getMetadata();
    var group = metadata.getOrDefault(METADATA_GROUP_KEY, "");
    if (group == null || group.isBlank()) {
      return journeysResponse.getMetadata().getOrDefault(METADATA_GROUP_KEY, "");
    }
    return group;
  }

  private String getConnection(RoutesResponse journeysResponse) {
    return ONE_STOP_CHILD.name().equals(journeysResponse.getRouteType()) ? "1" : "0";
  }
}
