package com.orionbus.service.routeinfo.channel;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EventStreamSeatScreenshot {
  private String travelPrice;
  private Long travelCompanyId;
  private String travelCompanyName;
  private String distributorIdentifier;
  private String departureDate;
  private String departureHour;
  private String arrivalDate;
  private String arrivalHour;
  private Long originId;
  private String originCity;
  private String originState;
  private Long destinationId;
  private String destinationCity;
  private String destinationState;
  private String serviceCode;
  private String serviceClass;
  private List<EventStreamSeat> seats;
  private Long clientId;
  private String platform;

  @JsonProperty("isLowFare")
  private boolean lowFare;
}
