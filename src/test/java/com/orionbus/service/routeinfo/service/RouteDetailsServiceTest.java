package com.orionbus.service.routeinfo.service;

import static com.orionbus.library.tracing.DefaultTracingKey.CLIENT_ID;
import static com.orionbus.library.tracing.DefaultTracingKey.DEBUG_TRACING_ID;
import static com.orionbus.library.tracing.DefaultTracingKey.TRANSACTION_ID;
import static java.lang.Boolean.TRUE;
import static java.util.Collections.emptyMap;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.loader.FixtureFactoryLoader;
import com.orionbus.library.tracing.TracingManager;
import com.orionbus.service.routeinfo.client.toggleflag.component.FeatureFlagComponent;
import com.orionbus.service.routeinfo.client.nova.J3ServiceClient;
import com.orionbus.service.routeinfo.client.nova.provider.J3ServiceClientProvider;
import com.orionbus.service.routeinfo.client.cache.service.SeatMapCacheService;
import com.orionbus.service.routeinfo.client.journeys.RoutesResponse;
import com.orionbus.service.routeinfo.client.journeys.RoutesServicesClient;
import com.orionbus.service.routeinfo.controller.inbound.RouteDetailsRequest;
import com.orionbus.service.routeinfo.controller.outbound.PlaceResponse;
import com.orionbus.service.routeinfo.controller.outbound.RouteDetailsResponse;
import com.orionbus.service.routeinfo.payload.J3SeatMapDTO;
import com.orionbus.service.routeinfo.payload.J3SeatPositionDTO;
import com.orionbus.service.routeinfo.payload.J3RouteDetailsDTO;
import com.orionbus.service.routeinfo.payload.PlaceScheduleDTO;
import com.orionbus.service.routeinfo.payload.ScheduleDTO;
import com.orionbus.service.routeinfo.payload.TravelCompanyDTO;
import com.orionbus.service.routeinfo.fault.J3ErrorException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RouteDetailsServiceTest {

  private static final String ROUTE_UUID = UUID.randomUUID().toString();
  private static final String TIME = "06:20:00";
  private static final String DEFAULT = "default";
  private static final DateTimeFormatter FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
  private static final String DEPARTURE_LOCAL_DATE_TIME = "2024-03-11T15:05:00";
  private static final String ARRIVAL_LOCAL_DATE_TIME = "2024-03-11T16:00:00";
  private static final long BOOKING_ID = 1L;
  private static final long ORIGIN_PLACE_ID = 1L;

  @Mock private RoutesServicesClient journeysServicesClient;
  @Mock private J3ServiceClientProvider novaServiceClientProvider;
  @Mock private J3ServiceClient novaServiceClient;
  @Mock private SeatScreenshotService seatScreenshotService;
  @Mock private TracingManager tracingManager;
  @Mock private SeatMapCacheService seatMapCacheService;
  @Mock private FeatureFlagComponent featureFlagComponent;

  @InjectMocks private RouteDetailsService routeDetailsService;

  @BeforeEach
  void setUp() {
    FixtureFactoryLoader.loadTemplates("com.orionbus.service.routeinfo.templates");
  }

  @Test
  void shouldReturnValidRouteDetailsResponse() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();
    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    when(novaServiceClientProvider.getJ3ServiceClient(anyString())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteDetailsWithRetries(any()))
        .thenReturn(createJ3RouteDetailsDTO(DEPARTURE_LOCAL_DATE_TIME, ARRIVAL_LOCAL_DATE_TIME));
    mockTracingValues();
    var outbound = routeDetailsService.getRouteDetails(routeDetailsRequest, false, false);
    assertNotNull(outbound);
  }

  @Test
  void shouldReturnInvalidRouteDetailsResponse() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();
    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    when(novaServiceClientProvider.getJ3ServiceClient(anyString())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteDetailsWithRetries(any())).thenReturn(null);
    var outbound =
        assertThrows(
            J3ErrorException.class,
            () -> routeDetailsService.getRouteDetails(routeDetailsRequest, false, false));

    assertTrue(outbound.getMessage().contains("Seat map not found for route id"));
    assertNotNull(outbound);
  }

  @Test
  void shouldReturnRouteDetailsResponseWithLowFareFalse() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();
    journeysResponse.getLowFare().setActive(Boolean.FALSE);
    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    when(novaServiceClientProvider.getJ3ServiceClient(anyString())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteDetailsWithRetries(any()))
        .thenReturn(createJ3RouteDetailsDTO(DEPARTURE_LOCAL_DATE_TIME, ARRIVAL_LOCAL_DATE_TIME));
    mockTracingValues();
    var outbound = routeDetailsService.getRouteDetails(routeDetailsRequest, false, false);
    assertNotNull(outbound);
    assertFalse(outbound.getLowFare());
  }

  @Test
  void shouldReturnRouteDetailsResponseWithoutLowFare() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();
    journeysResponse.setLowFare(null);
    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    when(novaServiceClientProvider.getJ3ServiceClient(anyString())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteDetailsWithRetries(any()))
        .thenReturn(createJ3RouteDetailsDTO(DEPARTURE_LOCAL_DATE_TIME, ARRIVAL_LOCAL_DATE_TIME));
    mockTracingValues();
    var outbound = routeDetailsService.getRouteDetails(routeDetailsRequest, false, true);
    assertNotNull(outbound);
    assertFalse(outbound.getLowFare());
  }

  @Test
  void shouldThrowErrorWhenDepartureDateIsGreaterThanArrivalDate() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();
    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    when(novaServiceClientProvider.getJ3ServiceClient(anyString())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteDetailsWithRetries(any()))
        .thenReturn(createJ3RouteDetailsDTO("2024-03-12T15:05:00", ARRIVAL_LOCAL_DATE_TIME));
    assertThrows(
        IllegalArgumentException.class,
        () -> routeDetailsService.getRouteDetails(routeDetailsRequest, false, false));
  }

  @Test
  void shouldReturnRouteDetailsFromCacheWhenCacheIsEnabledAndDataIsPresent() {
    var routeDetailsRequest = new RouteDetailsRequest(ROUTE_UUID, 2, true, false, true);
    RouteDetailsResponse routeDetailsResponse =
        Fixture.from(RouteDetailsResponse.class).gimme("valid");
    when(seatMapCacheService.getSeatMap(any(), any())).thenReturn(routeDetailsResponse);
    when(featureFlagComponent.isSeatMapCacheEnabled()).thenReturn(true);
    var outbound = routeDetailsService.getRouteDetails(routeDetailsRequest, false, true);
    assertNotNull(outbound);
    verify(seatMapCacheService, times(1)).getSeatMap(any(), any());
  }

  @Test
  void shouldUpdateCacheWhenCacheIsEnabledAndDataIsFetchedFromSource() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();
    J3RouteDetailsDTO novaRouteDetailsDTO =
        createJ3RouteDetailsDTO(DEPARTURE_LOCAL_DATE_TIME, ARRIVAL_LOCAL_DATE_TIME);
    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    when(novaServiceClientProvider.getJ3ServiceClient(anyString())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteDetailsWithRetries(any())).thenReturn(novaRouteDetailsDTO);
    when(featureFlagComponent.isSeatMapCacheEnabled()).thenReturn(true);

    var outbound = routeDetailsService.getRouteDetails(routeDetailsRequest, false, true);

    assertNotNull(outbound);
    assertFalse(outbound.isCached(), "Expected outbound not to be from cached");
    verify(seatMapCacheService, times(1)).saveSeatMapToCache(any(), any(), any());
  }

  @Test
  void shouldReturnNullAndValidExceptionAndNotSaveSeatMapCache() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();
    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    when(novaServiceClientProvider.getJ3ServiceClient(anyString())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteDetailsWithRetries(any())).thenReturn(null);
    var outbound =
        assertThrows(
            J3ErrorException.class,
            () -> routeDetailsService.getRouteDetails(routeDetailsRequest, false, false));
    assertTrue(outbound.getMessage().contains("Seat map not found for route id"));
  }

  @Test
  void shouldReturnNullAndValidExceptionAndDataIsNotPresent() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();
    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    var outbound =
        assertThrows(
            Exception.class,
            () -> routeDetailsService.getRouteDetails(routeDetailsRequest, false, false));
    assertTrue(outbound.getMessage().contains("is null"));
  }

  @Test
  void shouldReturnRouteDetailsFromCacheWhenFetchFromSourceFails() {
    var routeDetailsRequest = new RouteDetailsRequest(ROUTE_UUID, 2, true, false, true);
    RouteDetailsResponse routeDetailsResponse =
        Fixture.from(RouteDetailsResponse.class).gimme("valid");
    when(seatMapCacheService.getSeatMap(any(), any())).thenReturn(routeDetailsResponse);
    when(featureFlagComponent.isSeatMapCacheEnabled()).thenReturn(true);
    var outbound = routeDetailsService.getRouteDetails(routeDetailsRequest, false, false);
    assertNotNull(outbound);
    verify(seatMapCacheService, times(1)).getSeatMap(any(), any());
    verify(seatMapCacheService, never()).saveSeatMapToCache(any(), any(), any());
  }

  @Test
  void shouldHandleCacheSaveFailureGracefully() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();
    J3RouteDetailsDTO novaRouteDetailsDTO =
        createJ3RouteDetailsDTO(DEPARTURE_LOCAL_DATE_TIME, ARRIVAL_LOCAL_DATE_TIME);

    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    when(novaServiceClientProvider.getJ3ServiceClient(anyString())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteDetailsWithRetries(any())).thenReturn(novaRouteDetailsDTO);
    when(featureFlagComponent.isSeatMapCacheEnabled()).thenReturn(true);

    doThrow(new RuntimeException("Cache save failure"))
        .when(seatMapCacheService)
        .saveSeatMapToCache(any(), any(), any());
    try {
      routeDetailsService.getRouteDetails(routeDetailsRequest, false, true);
    } catch (RuntimeException e) {
      assertTrue(e.getMessage().contains("Cache save failure"));
    }
    verify(seatMapCacheService, times(1)).saveSeatMapToCache(any(), any(), any());
  }

  @Test
  void shouldReturnCachedDataWhenCacheEnabledAndFetchFailsWithNoCache() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();

    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    when(novaServiceClientProvider.getJ3ServiceClient(anyString())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteDetailsWithRetries(any()))
        .thenThrow(new RuntimeException("API failure"));

    assertThrows(
        Exception.class, () -> routeDetailsService.getRouteDetails(routeDetailsRequest, false, false));
  }

  @Test
  void shouldNotSaveToCacheWhenFeatureFlagIsDisabled() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();
    J3RouteDetailsDTO novaRouteDetailsDTO =
        createJ3RouteDetailsDTO(DEPARTURE_LOCAL_DATE_TIME, ARRIVAL_LOCAL_DATE_TIME);

    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    when(novaServiceClientProvider.getJ3ServiceClient(anyString())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteDetailsWithRetries(any())).thenReturn(novaRouteDetailsDTO);
    when(featureFlagComponent.isSeatMapCacheEnabled()).thenReturn(false);

    var outbound = routeDetailsService.getRouteDetails(routeDetailsRequest, false, true);

    assertNotNull(outbound);
    verify(seatMapCacheService, never()).saveSeatMapToCache(any(), any(), any());
  }

  @Test
  void shouldReturnValidResponseForExtendedFlow() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();

    when(featureFlagComponent.isSeatMapCacheEnabled()).thenReturn(true);
    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    when(novaServiceClientProvider.getJ3ServiceClient(anyString())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteDetailsWithRetries(any()))
        .thenReturn(createJ3RouteDetailsDTO(DEPARTURE_LOCAL_DATE_TIME, ARRIVAL_LOCAL_DATE_TIME));

    var outbound = routeDetailsService.getRouteDetails(routeDetailsRequest, false, true);

    assertNotNull(outbound);
    if (outbound.getError() != null) {
      org.junit.jupiter.api.Assertions.fail("Response should not have error object");
    }
    verify(seatMapCacheService).saveSeatMapToCache(any(), any(), any());
  }

  @Test
  void shouldReturnErrorObjectForExtendedFlowWhenProcessingFails() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();

    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    when(novaServiceClientProvider.getJ3ServiceClient(anyString())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteDetailsWithRetries(any()))
        .thenThrow(new RuntimeException("J3 Down"));

    when(tracingManager.getTracingValue(TRANSACTION_ID)).thenReturn("tx-123");

    var outbound = routeDetailsService.getRouteDetails(routeDetailsRequest, false, true);

    assertNotNull(outbound);
    assertNotNull(outbound.getError(), "Error object should be present");
    assertTrue(outbound.getError().getMessage().contains("J3 Down"));
    assertNotNull(outbound.getTravelCompany(), "TravelCompany should be present");
    assertNotNull(outbound.getTravelCompany().getSlug(), "TravelCompany slug should be present");
    assertNotNull(outbound.getUuid(), "UUID should be present");
    assertNotNull(outbound.getType(), "Type should be present");
    verify(seatMapCacheService, never()).saveSeatMapToCache(any(), any(), any());
  }

  @Test
  void shouldReturnCachedDataForExtendedFlow() {
    var routeDetailsRequest = new RouteDetailsRequest(ROUTE_UUID, 2, true, false, true);
    RouteDetailsResponse cachedResponse = Fixture.from(RouteDetailsResponse.class).gimme("valid");

    when(featureFlagComponent.isSeatMapCacheEnabled()).thenReturn(true);
    when(seatMapCacheService.getSeatMap(any(), any())).thenReturn(cachedResponse);

    var outbound = routeDetailsService.getRouteDetails(routeDetailsRequest, false, true);

    assertNotNull(outbound);
    verify(journeysServicesClient, never()).getRouteById(any(), any(), anyBoolean(), anyBoolean());
  }

  @Test
  void shouldSendConnectionFlagOneForOneStopChildRoute() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();
    journeysResponse.setRouteType("ONE_STOP_CHILD");

    when(featureFlagComponent.isSeatMapCacheEnabled()).thenReturn(false);
    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    when(novaServiceClientProvider.getJ3ServiceClient(anyString())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteDetailsWithRetries(any()))
        .thenReturn(createJ3RouteDetailsDTO(DEPARTURE_LOCAL_DATE_TIME, ARRIVAL_LOCAL_DATE_TIME));

    routeDetailsService.getRouteDetails(routeDetailsRequest, false, true);

    verify(novaServiceClient)
        .getRouteDetailsWithRetries(
            org.mockito.ArgumentMatchers.argThat(req -> req.getConnection().equals("1")));
  }

  @Test
  void shouldPrioritizeTravelCompanyMetadataForGroup() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();

    journeysResponse.getTravelCompany().setMetadata(Map.of("grupo", "GrupoPrioritario"));
    journeysResponse.setMetadata(Map.of("grupo", "GrupoSecundario"));

    when(featureFlagComponent.isSeatMapCacheEnabled()).thenReturn(false);
    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    when(novaServiceClientProvider.getJ3ServiceClient(anyString())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteDetailsWithRetries(any()))
        .thenReturn(createJ3RouteDetailsDTO(DEPARTURE_LOCAL_DATE_TIME, ARRIVAL_LOCAL_DATE_TIME));

    routeDetailsService.getRouteDetails(routeDetailsRequest, false, false);

    verify(novaServiceClient)
        .getRouteDetailsWithRetries(
            org.mockito.ArgumentMatchers.argThat(req -> req.getGroup().equals("GrupoPrioritario")));
  }

  @Test
  void shouldFallbackToRouteMetadataWhenTravelCompanyMetadataMissing() {
    var routeDetailsRequest = buildRouteDetailsRequest();
    RoutesResponse journeysResponse = createRoutesResponse();

    journeysResponse.getTravelCompany().setMetadata(emptyMap());
    journeysResponse.setMetadata(Map.of("grupo", "GrupoFallback"));

    when(featureFlagComponent.isSeatMapCacheEnabled()).thenReturn(false);
    when(journeysServicesClient.getRouteById(anyString(), anyInt(), anyBoolean(), anyBoolean()))
        .thenReturn(journeysResponse);
    when(novaServiceClientProvider.getJ3ServiceClient(anyString())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteDetailsWithRetries(any()))
        .thenReturn(createJ3RouteDetailsDTO(DEPARTURE_LOCAL_DATE_TIME, ARRIVAL_LOCAL_DATE_TIME));

    routeDetailsService.getRouteDetails(routeDetailsRequest, false, true);

    verify(novaServiceClient)
        .getRouteDetailsWithRetries(
            org.mockito.ArgumentMatchers.argThat(req -> req.getGroup().equals("GrupoFallback")));
  }

  private RouteDetailsRequest buildRouteDetailsRequest() {
    return new RouteDetailsRequest(ROUTE_UUID, 2, true, false, false);
  }

  private RoutesResponse createRoutesResponse() {
    RoutesResponse journeysResponse = Fixture.from(RoutesResponse.class).gimme("valid");
    journeysResponse.getBookingEngine().setId(BOOKING_ID);
    journeysResponse.setOriginPlaceId(ORIGIN_PLACE_ID);
    journeysResponse.setOriginPlace(Fixture.from(PlaceResponse.class).gimme("valid"));
    journeysResponse.setDestinationPlace(Fixture.from(PlaceResponse.class).gimme("valid"));
    return journeysResponse;
  }

  private J3RouteDetailsDTO createJ3RouteDetailsDTO(
      String departureDateTime, String arrivalDateTime) {
    return new J3RouteDetailsDTO(
        "514595bc-37e9-38ad-9d49-42bb3cbf2e62",
        "teste",
        "123",
        TRUE,
        "BR",
        createJ3Price(),
        null,
        createJ3SeatMap(),
        createTravelCompanyDTO(),
        "bus company",
        createDepartureDTO(departureDateTime),
        createArrivalDTO(arrivalDateTime),
        "from",
        "to",
        emptyMap(),
        true);
  }

  private Map<String, BigDecimal> createJ3Price() {
    return Map.of(DEFAULT, BigDecimal.valueOf(209.0));
  }

  private List<J3SeatMapDTO> createJ3SeatMap() {
    return List.of(
        J3SeatMapDTO.builder()
            .label("")
            .prices(createJ3SeatMapPrice())
            .available(TRUE)
            .position(createJ3PositionDTO())
            .type("V")
            .seatType("V")
            .features(emptyMap())
            .meta(emptyMap())
            .build());
  }

  private Map<String, String> createJ3SeatMapPrice() {
    return Map.of(DEFAULT, "209.0");
  }

  private J3SeatPositionDTO createJ3PositionDTO() {
    return J3SeatPositionDTO.builder().x(0).y(4).z(0).build();
  }

  private TravelCompanyDTO createTravelCompanyDTO() {
    return TravelCompanyDTO.builder()
        .id("0")
        .name("bus company")
        .logo("logo.png")
        .remoteCode("remoteCode")
        .build();
  }

  private PlaceScheduleDTO createDepartureDTO(String departureDateTime) {
    return PlaceScheduleDTO.builder()
        .dateTime(LocalDateTime.parse(departureDateTime, FORMATTER))
        .time(TIME)
        .scheduleDto(createScheduleDTO())
        .build();
  }

  private ScheduleDTO createScheduleDTO() {
    return new ScheduleDTO("2024-03-12", TIME, "America/Sao_Paulo");
  }

  private PlaceScheduleDTO createArrivalDTO(String arrivalDateTime) {
    return PlaceScheduleDTO.builder()
        .dateTime(LocalDateTime.parse(arrivalDateTime, FORMATTER))
        .scheduleDto(createScheduleDTO())
        .time(TIME)
        .build();
  }

  private void mockTracingValues() {
    when(tracingManager.getTracingValue(TRANSACTION_ID)).thenReturn("transactionId");
    when(tracingManager.getTracingValue(DEBUG_TRACING_ID)).thenReturn("debugTracingId");
    when(tracingManager.getTracingValue(CLIENT_ID)).thenReturn("clientId");
  }
}
