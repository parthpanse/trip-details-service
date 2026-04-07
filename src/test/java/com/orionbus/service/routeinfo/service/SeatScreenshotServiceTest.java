package com.orionbus.service.routeinfo.service;

import static java.math.BigDecimal.TEN;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.amazonaws.services.sns.entity.MessageAttributeValue;
import com.orionbus.library.tracing.TracingKey;
import com.orionbus.library.tracing.TracingManager;
import com.orionbus.service.routeinfo.controller.outbound.BusResponse;
import com.orionbus.service.routeinfo.controller.outbound.PlaceDetailsResponse;
import com.orionbus.service.routeinfo.controller.outbound.PlaceResponse;
import com.orionbus.service.routeinfo.controller.outbound.Position;
import com.orionbus.service.routeinfo.controller.outbound.ScheduleResponse;
import com.orionbus.service.routeinfo.controller.outbound.SeatMap;
import com.orionbus.service.routeinfo.controller.outbound.TravelCompanyResponse;
import com.orionbus.service.routeinfo.controller.outbound.RouteDetailsResponse;
import com.orionbus.service.routeinfo.channel.EventStreamMessage;
import com.orionbus.service.routeinfo.channel.EventStreamMessageService;
import com.orionbus.service.routeinfo.channel.EventStreamMessageServiceException;
import com.orionbus.service.routeinfo.channel.TopicNotificationRequest;
import com.orionbus.service.routeinfo.channel.TopicService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

@ExtendWith(MockitoExtension.class)
class SeatScreenshotServiceTest {
  public static final String UUID = java.util.UUID.randomUUID().toString();
  private final String DEFAULT = "default";
  private final String CURRENCY = "BRL";
  private final String BUS_NAME = "leito";
  private final Integer ID = 1;
  private final String FROM = "Sao Paulo, SP - Tiete";
  private final String TO = "Rio de Janeiro, RJ - Rodov. do Rio";
  private final String TIME = "06:01:00";
  @Mock private EventStreamMessageService eventStreamMessageService;
  @Mock private TopicService channelService;
  @Mock private TracingManager tracingManager;
  @Mock private Logger logger;
  private final String channelArn = "channelArn";
  private SeatScreenshotService seatScreenshotService;

  @BeforeEach
  void setup() {
    seatScreenshotService =
        new SeatScreenshotService(
            eventStreamMessageService, channelService, channelArn, tracingManager, logger);
  }

  @Test
  void itShouldSendAsyncNotifyTopicServiceWithSuccess() {
    RouteDetailsResponse routeDetailsResponse = createRouteDetailsResponse(false);
    Map<String, MessageAttributeValue> defaultTransactionInformation = new HashMap<>();
    Map<TracingKey, String> defaultTracingKeys = new HashMap<>();

    TopicNotificationRequest<EventStreamMessage> expectedRequest =
        new TopicNotificationRequest<>(createEventStreamMessage(), defaultTransactionInformation);

    when(eventStreamMessageService.createEventStreamMessage(any()))
        .thenReturn(createEventStreamMessage());

    seatScreenshotService.sendAsync(routeDetailsResponse, defaultTracingKeys);

    verify(channelService).notify(expectedRequest, channelArn);
  }

  @Test
  void itShouldSendAsyncNotifyTopicServiceWithSuccessWhenSeatMapLabelIsNull() {
    RouteDetailsResponse routeDetailsResponse = createRouteDetailsResponse(true);
    Map<String, MessageAttributeValue> defaultTransactionInformation = new HashMap<>();
    Map<TracingKey, String> defaultTracingKeys = new HashMap<>();

    TopicNotificationRequest<EventStreamMessage> expectedRequest =
        new TopicNotificationRequest<>(createEventStreamMessage(), defaultTransactionInformation);

    when(eventStreamMessageService.createEventStreamMessage(any()))
        .thenReturn(createEventStreamMessage());

    seatScreenshotService.sendAsync(routeDetailsResponse, defaultTracingKeys);

    verify(channelService).notify(expectedRequest, channelArn);
  }

  @Test
  void itShouldSendAsyncAndReturnError() {
    String expectedErrorMessage = "Error while trying to post the message";
    RouteDetailsResponse routeDetailsResponse = createRouteDetailsResponse(false);
    Map<TracingKey, String> defaultTracingKeys = new HashMap<>();

    when(eventStreamMessageService.createEventStreamMessage(anyMap()))
        .thenThrow(new EventStreamMessageServiceException(expectedErrorMessage, new Exception()));

    seatScreenshotService.sendAsync(routeDetailsResponse, defaultTracingKeys);

    verify(logger).error(anyString(), any(Exception.class));
  }

  private RouteDetailsResponse createRouteDetailsResponse(boolean isLabelNull) {
    TravelCompanyResponse travelCompanyResponse = createTravelCompanyResponse();
    PlaceResponse originPlace = createOriginPlaceResponse();
    PlaceResponse destinationPlace = createDestinationPlaceResponse();
    ScheduleResponse scheduleResponse = createScheduleResponse();
    PlaceDetailsResponse departureResponse = createDepartureResponse(originPlace, scheduleResponse);
    PlaceDetailsResponse arrivalResponse =
        createArrivalResponse(destinationPlace, scheduleResponse);
    BusResponse busResponse = createBusResponse();

    Map<String, BigDecimal> price = Map.of(DEFAULT, TEN);
    Map<String, BigDecimal> referencePrice = Map.of(DEFAULT, TEN);
    Map<String, BigDecimal> originalPrice = Map.of(DEFAULT, TEN);
    List<SeatMap> seatMaps = isLabelNull ? createSeatMapLabelNull() : createSeatMap();
    return RouteDetailsResponse.builder()
        .uuid(UUID)
        .currency(CURRENCY)
        .price(price)
        .referencePrice(referencePrice)
        .originalPrice(originalPrice)
        .discounts(null)
        .map(seatMaps)
        .travelCompany(travelCompanyResponse)
        .busName(BUS_NAME)
        .departure(departureResponse)
        .arrival(arrivalResponse)
        .from(FROM)
        .to(TO)
        .metadata(Map.of())
        .availableSeats(1)
        .bus(busResponse)
        .type("DIRECT")
        .lowFareAvailableSeats(0)
        .lowFare(false)
        .originRemoteCode(1L)
        .destinationRemoteCode(2L)
        .duration("1h 40m")
        .cached(false)
        .build();
  }

  private BusResponse createBusResponse() {
    return new BusResponse(ID.toString(), BUS_NAME);
  }

  private PlaceDetailsResponse createArrivalResponse(
      PlaceResponse placeResponse, ScheduleResponse scheduleResponse) {
    return new PlaceDetailsResponse(TO, placeResponse, LocalDateTime.now(), TIME, scheduleResponse);
  }

  private PlaceDetailsResponse createDepartureResponse(
      PlaceResponse placeResponse, ScheduleResponse scheduleResponse) {
    return new PlaceDetailsResponse(
        FROM, placeResponse, LocalDateTime.now(), TIME, scheduleResponse);
  }

  private ScheduleResponse createScheduleResponse() {
    return new ScheduleResponse("2024-01-25", TIME, "America/Sao_Paulo");
  }

  private List<SeatMap> createSeatMap() {
    SeatMap seatMap = new SeatMap("", true, null, new Position(0, 0, 0));
    return List.of(seatMap);
  }

  private List<SeatMap> createSeatMapLabelNull() {
    SeatMap seatMap = new SeatMap("1", true, null, new Position(0, 0, 0));
    SeatMap secondSeatMap = new SeatMap(null, true, null, new Position(1, 0, 0));
    return List.of(seatMap, secondSeatMap);
  }

  private PlaceResponse createOriginPlaceResponse() {
    return new PlaceResponse(
        ID,
        FROM,
        "sao-paulo-tiete-sp",
        "São Paulo",
        "São Paulo",
        "Brasil",
        "Terminal Rodoviário do Tietê - São Paulo",
        "Address",
        1D,
        2D,
        "1");
  }

  private PlaceResponse createDestinationPlaceResponse() {
    return new PlaceResponse(
        ID,
        TO,
        "rio-de-janeiro-rj",
        "Rio de Janeiro",
        "Rio de Janeiro",
        "Brasil",
        "Rodoviária do Rio",
        "Address",
        1D,
        2D,
        "2");
  }

  private TravelCompanyResponse createTravelCompanyResponse() {
    return new TravelCompanyResponse(
        ID.toString(),
        "penha",
        "logo",
        "remoteCode",
        new TravelCompanyResponse.ValidationResponse(false),
        "slug",
        1L,
        "platform");
  }

  private EventStreamMessage createEventStreamMessage() {
    return new EventStreamMessage(
        UUID,
        "signingTimestamp",
        "signature",
        "2024-01-18T19:15:03.323Z",
        "data",
        "eventSoource",
        false);
  }
}
