package com.orionbus.service.routeinfo.transformer;

import static com.orionbus.service.routeinfo.constants.CurrencyEnum.BRAZIL;

import com.orionbus.service.routeinfo.client.journeys.LowFare;
import com.orionbus.service.routeinfo.client.journeys.ServiceClass;
import com.orionbus.service.routeinfo.client.journeys.TravelCompany;
import com.orionbus.service.routeinfo.client.journeys.RoutesResponse;
import com.orionbus.service.routeinfo.controller.outbound.*;
import com.orionbus.service.routeinfo.payload.DiscountsDTO;
import com.orionbus.service.routeinfo.payload.J3SeatMapDTO;
import com.orionbus.service.routeinfo.payload.J3RouteDetailsDTO;
import com.orionbus.service.routeinfo.payload.PlaceScheduleDTO;
import com.orionbus.service.routeinfo.helpers.DurationUtils;
import com.orionbus.service.routeinfo.helpers.SlugUtil;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RouteDetailsResponseMapper {

  private RouteDetailsResponseMapper() throws IllegalAccessException {
    throw new IllegalAccessException();
  }

  private static final DateTimeFormatter timeFormatter = DateTimeFormatter.ISO_LOCAL_TIME;
  private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE;
  private static final String DEFAULT_PRICE_KEY = "default";
  private static final String TIMEZONE = "America/Sao_Paulo";
  private static final String GONTIJO = "GONTIJO";

  public static RouteDetailsResponse from(
      RoutesResponse journeysResponse, J3RouteDetailsDTO novaRouteDetailsDTO, boolean extended) {

    var departureResponse =
        createPlacesResponse(journeysResponse.getOriginPlace(), novaRouteDetailsDTO.getDeparture());
    var arrivalResponse =
        createPlacesResponse(journeysResponse.getDestinationPlace(), novaRouteDetailsDTO.getArrival());

    var price = getPrice(journeysResponse, novaRouteDetailsDTO);

    var builder =
        RouteDetailsResponse.builder()
            .uuid(novaRouteDetailsDTO.getUuid())
            .currency(BRAZIL.getCode())
            .price(price)
            .referencePrice(
                createReferencePrice(
                    journeysResponse.getReferencePrice(), price.get(DEFAULT_PRICE_KEY)))
            .originalPrice(createOriginalPrice(novaRouteDetailsDTO.getPrice().get(DEFAULT_PRICE_KEY)))
            .discounts(createDiscounts(novaRouteDetailsDTO.getDiscounts()))
            .map(createSeatMap(novaRouteDetailsDTO.getMap()))
            .travelCompany(createTravelCompanyResponse(journeysResponse.getTravelCompany()))
            .busName(journeysResponse.getServiceClass().getName())
            .serviceCode(novaRouteDetailsDTO.getServiceCode())
            .from(departureResponse.getPlaceName())
            .to(arrivalResponse.getPlaceName())
            .departure(departureResponse)
            .arrival(arrivalResponse)
            .metadata(novaRouteDetailsDTO.getMetadata())
            .availableSeats(novaRouteInfoDTO.countAvailableSeats())
            .type(journeysResponse.getRouteType())
            .lowFareAvailableSeats(getLowFareAvailableSeats(journeysResponse.getLowFare()))
            .lowFare(journeysResponse.lowFareIsActive())
            .originRemoteCode(journeysResponse.getOriginRemoteCode())
            .destinationRemoteCode(journeysResponse.getDestinationRemoteCode())
            .duration(
                DurationUtils.getDuration(
                    departureResponse.getSchedule(), arrivalResponse.getSchedule()));

    if (extended) {
      builder
          .bus(null)
          .serviceClass(createBusResponse(journeysResponse.getServiceClass()))
          .hasElectronicBoardingPass(
              journeysResponse.getTravelCompany().getHasElectronicBoardingPass())
          .hasBoardingPass(novaRouteDetailsDTO.getBpe());
      if (journeysResponse.getAnttServiceClass() != null) {
        builder.anttServiceClass(createBusResponse(journeysResponse.getAnttServiceClass()));
      }
    } else {
      builder.bus(createBusResponse(journeysResponse.getServiceClass()));
    }

    return builder.build();
  }

  private static Map<String, Discount> createDiscounts(DiscountsDTO discountsDTO) {
    if (discountsDTO != null) {
      Map<String, Discount> seats = new HashMap<>();
      discountsDTO
          .getSeats()
          .forEach(
              (key, value) -> seats.put(key, J3RouteDetailsDiscountMapper.payloadToDiscount(value)));
      return seats;
    }
    return null;
  }

  private static Map<String, BigDecimal> getPrice(
      RoutesResponse journeysResponse, J3RouteDetailsDTO novaRouteDetailsDTO) {
    return journeysResponse.lowFareIsActive()
        ? Map.of(DEFAULT_PRICE_KEY, journeysResponse.getLowFare().getPrice())
        : novaRouteDetailsDTO.getPrice();
  }

  private static Integer getLowFareAvailableSeats(LowFare lowFare) {
    if (lowFare == null) {
      return 0;
    }
    return lowFare.getAvailableSeats();
  }

  private static PlaceDetailsResponse createPlacesResponse(
      PlaceResponse place, PlaceScheduleDTO placeScheduleDTO) {
    return new PlaceDetailsResponse(
        place.getName(),
        place,
        placeScheduleDTO.getDateTime(),
        timeFormatter.format(placeScheduleDTO.getDateTime()),
        createScheduleResponse(placeScheduleDTO.getDateTime()));
  }

  private static ScheduleResponse createScheduleResponse(LocalDateTime dateTime) {
    return new ScheduleResponse(
        dateFormatter.format(dateTime), timeFormatter.format(dateTime), TIMEZONE);
  }

  private static TravelCompanyResponse createTravelCompanyResponse(TravelCompany travelCompany) {
    boolean validation = GONTIJO.equalsIgnoreCase(travelCompany.getRemoteCode());
    return new TravelCompanyResponse(
        travelCompany.getId().toString(),
        travelCompany.getName(),
        travelCompany.getLogo(),
        travelCompany.getRemoteCode(),
        new TravelCompanyResponse.ValidationResponse(validation),
        SlugUtil.slugfy(travelCompany.getRemoteCode()),
        travelCompany.getClientId(),
        travelCompany.getPlatform());
  }

  private static Map<String, BigDecimal> createReferencePrice(
      BigDecimal referencePrice, BigDecimal originalPrice) {
    return Map.of(
        DEFAULT_PRICE_KEY,
        baselineFare.compareTo(BigDecimal.ZERO) == 0 ? originalPrice : referencePrice);
  }

  private static Map<String, BigDecimal> createOriginalPrice(BigDecimal originalPrice) {
    return Map.of(DEFAULT_PRICE_KEY, originalPrice);
  }

  private static List<SeatMap> createSeatMap(List<J3SeatMapDTO> novaSeatsMap) {
    int minZ = novaSeatsMap.stream().mapToInt(s -> s.getPosition().getZ()).min().orElse(0);

    return novaSeatsMap.stream()
        .map(
            seat -> {
              seat.getPosition().setZ(seat.getPosition().getZ() - minZ);
              return SeatMap.valueOf(seat);
            })
        .toList();
  }

  private static BusResponse createBusResponse(ServiceClass serviceClass) {
    return new BusResponse(serviceClass.getId().toString(), serviceClass.getName());
  }
}
