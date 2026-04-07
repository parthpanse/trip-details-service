package com.orionbus.service.routeinfo.client.journeys;

import com.orionbus.service.routeinfo.controller.outbound.PlaceResponse;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoutesResponse {
  private String uuid;
  private Long originPlaceId;
  private Long destinationPlaceId;
  private BigDecimal referencePrice;
  private BigDecimal originalPrice;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
  private LocalDateTime departureDateTime;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
  private LocalDateTime arrivalDateTime;

  private String routeType;
  private Map<String, String> metadata;
  private TravelCompany travelCompany;
  private BookingEngine bookingEngine;
  private LowFare lowFare;
  private ServiceClass serviceClass;
  private ServiceClass anttServiceClass;
  private Long originRemoteCode;
  private Long destinationRemoteCode;
  private PlaceResponse originPlace;
  private PlaceResponse destinationPlace;

  public boolean lowFareIsActive() {
    return this.getLowFare() != null && getLowFare().getActive() != null && lowFare.getActive();
  }
}
