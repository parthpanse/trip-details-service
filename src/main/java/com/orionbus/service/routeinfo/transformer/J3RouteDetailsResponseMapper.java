package com.orionbus.service.routeinfo.transformer;

import static java.util.Collections.emptyMap;
import static java.util.Collections.singletonMap;
import static java.util.stream.Collectors.toList;

import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayoutSectionItem;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteResponse;
import com.orionbus.service.routeinfo.client.nova.inbound.J3RouteDetailsRequest;
import com.orionbus.service.routeinfo.payload.DiscountsDTO;
import com.orionbus.service.routeinfo.payload.J3SeatMapDTO;
import com.orionbus.service.routeinfo.payload.J3SeatPositionDTO;
import com.orionbus.service.routeinfo.payload.J3RouteDetailsDTO;
import com.orionbus.service.routeinfo.payload.PlaceScheduleDTO;
import com.orionbus.service.routeinfo.payload.TravelCompanyDTO;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Map;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.XMLGregorianCalendar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class J3RouteDetailsResponseMapper {

  private static final Logger log = LoggerFactory.getLogger(J3RouteDetailsResponseMapper.class);
  private static final String PRICE_DEFAULT_KEY = "default";
  private static final String MESSAGE_METADATA_KEY = "MESSAGE_ROUTE_DETAILS";

  private J3RouteDetailsResponseMapper() throws IllegalAccessException {
    throw new IllegalAccessException();
  }

  public static J3RouteDetailsDTO from(J3RouteDetailsRequest inbound, J3RouteResponse novaRouteResponse) {
    return J3RouteDetailsDTO.builder()
        .uuid(inbound.getUuid())
        .serviceCode(novaRouteResponse.getService())
        .travelCompany(buildTravelCompanyDTO(novaRouteResponse))
        .price(buildPrice(novaRouteResponse))
        .discounts(buildDiscounts(inbound, novaRouteResponse))
        .metadata(buildServiceMessage(novaRouteResponse))
        .map(buildJ3SeatMaps(novaRouteResponse))
        .departure(buildDepartureDTO(novaRouteResponse))
        .arrival(buildArrivalDTO(novaRouteResponse))
        .bpe(novaRouteResponse.getBpe())
        .build();
  }

  private static DiscountsDTO buildDiscounts(
      J3RouteDetailsRequest inbound, J3RouteResponse novaRouteResponse) {
    if (Boolean.TRUE.equals(inbound.getDiscount())) {
      return J3RouteDetailsDiscountMapper.buildDiscounts(novaRouteResponse);
    } else {
      novaRouteResponse
          .getLayout()
          .getSection()
          .getItem()
          .forEach(item -> item.getSeat().setDiscounts(null));
      return null;
    }
  }

  private static TravelCompanyDTO buildTravelCompanyDTO(J3RouteResponse novaRouteResponse) {
    return TravelCompanyDTO.builder().name(novaRouteResponse.getCompany()).build();
  }

  private static Map<String, BigDecimal> buildPrice(J3RouteResponse novaRouteResponse) {
    return singletonMap(PRICE_DEFAULT_KEY, novaRouteResponse.getPrice());
  }

  private static Map<String, String> buildServiceMessage(J3RouteResponse novaRouteResponse) {
    String serviceMessage = novaRouteResponse.getServiceMessage();

    if (serviceMessage == null || serviceMessage.isEmpty()) {
      return emptyMap();
    }

    return singletonMap(MESSAGE_METADATA_KEY, serviceMessage);
  }

  private static List<J3SeatMapDTO> buildJ3SeatMaps(J3RouteResponse novaRouteResponse) {
    return novaRouteResponse.getLayout().getSection().getItem().stream()
        .map(J3RouteDetailsResponseMapper::buildJ3SeatPosition)
        .map(entry -> buildJ3SeatMapDTO(entry.getKey(), entry.getValue()))
        .collect(toList());
  }

  private static Map.Entry<J3RouteLayoutSectionItem, J3SeatPositionDTO> buildJ3SeatPosition(
      J3RouteLayoutSectionItem novaRouteLayoutSectionItem) {
    return Map.entry(novaRouteLayoutSectionItem, J3SeatPositionMapper.from(novaRouteLayoutSectionItem));
  }

  private static J3SeatMapDTO buildJ3SeatMapDTO(
      J3RouteLayoutSectionItem novaRouteLayoutSectionItem, J3SeatPositionDTO novaSeatPositionDTO) {
    return J3SeatMapMapper.from(novaRouteLayoutSectionItem, novaSeatPositionDTO);
  }

  private static PlaceScheduleDTO buildDepartureDTO(J3RouteResponse novaRouteResponse) {
    var builder = PlaceScheduleDTO.builder();

    try {
      var departureCalendar = novaRouteResponse.getDeparture().getTime().toGregorianCalendar();
      XMLGregorianCalendar dateCalendar = novaRouteResponse.getDate();
      ZonedDateTime departureZonedTime = createZonedTime(departureCalendar, dateCalendar);

      builder.dateTime(departureZonedTime.toLocalDateTime());
    } catch (DatatypeConfigurationException fault) {
      log.error("There was an error to get departure time: {}", fault.getMessage(), fault);
    }

    return builder.build();
  }

  private static PlaceScheduleDTO buildArrivalDTO(J3RouteResponse novaRouteResponse) {
    var builder = PlaceScheduleDTO.builder();

    try {
      var departureCalendar = novaRouteResponse.getArrival().getTime().toGregorianCalendar();
      XMLGregorianCalendar dateCalendar = novaRouteResponse.getDate();
      var arrivalZonedDateTime = createZonedTime(departureCalendar, dateCalendar);
      arrivalZonedDateTime =
          arrivalZonedDateTime.plusDays(Long.parseLong(novaRouteResponse.getArrival().getDay()));

      builder.dateTime(arrivalZonedDateTime.toLocalDateTime());
    } catch (DatatypeConfigurationException fault) {
      log.error("There was an error to get arrival time: {}", fault.getMessage(), fault);
    }

    return builder.build();
  }

  private static ZonedDateTime createZonedTime(
      GregorianCalendar departureCalendar, XMLGregorianCalendar dateCalendar) {
    departureCalendar.set(
        dateCalendar.getYear(), dateCalendar.getMonth() - 1, dateCalendar.getDay());
    return departureCalendar.toZonedDateTime();
  }
}
