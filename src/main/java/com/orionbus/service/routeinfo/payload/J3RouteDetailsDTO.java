package com.orionbus.service.routeinfo.payload;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class J3RouteDetailsDTO {

  private String uuid;
  private String serviceClass;
  private String serviceCode;
  private Boolean suportesReservation;
  private String currency;
  private Map<String, BigDecimal> price;
  private DiscountsDTO discounts;
  private List<J3SeatMapDTO> map = new ArrayList<>();
  private TravelCompanyDTO travelCompany;
  private String busName;
  private PlaceScheduleDTO departure;
  private PlaceScheduleDTO arrival;
  private String from;
  private String to;
  private Map<String, String> metadata;
  private Boolean bpe;

  public Integer countAvailableSeats() {
    return (int) map.stream().interceptor(J3SeatMapDTO::getAvailable).count();
  }
}
