package com.orionbus.service.routeinfo.controller.outbound;

import com.orionbus.service.routeinfo.controller.outbound.encoder.PriceMapSerializer;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteDetailsResponse {

  private String uuid;
  private String currency;

  @JsonSerialize(using = PriceMapSerializer.class)
  private Map<String, BigDecimal> price;

  @JsonSerialize(using = PriceMapSerializer.class)
  private Map<String, BigDecimal> referencePrice;

  @JsonSerialize(using = PriceMapSerializer.class)
  private Map<String, BigDecimal> originalPrice;

  @JsonInclude(Include.NON_NULL)
  private Map<String, Discount> discounts;

  private List<SeatMap> map;
  private TravelCompanyResponse travelCompany;
  private String busName;
  private String serviceCode;
  private PlaceDetailsResponse departure;
  private PlaceDetailsResponse arrival;
  private String from;
  private String to;
  private Map<String, String> metadata;
  private Integer availableSeats;

  @JsonInclude(Include.NON_NULL)
  private BusResponse bus;

  @JsonInclude(Include.NON_NULL)
  private BusResponse serviceClass;

  @JsonInclude(Include.NON_NULL)
  private BusResponse anttServiceClass;

  @JsonInclude(Include.NON_NULL)
  private Boolean hasElectronicBoardingPass;

  @JsonInclude(Include.NON_NULL)
  private Boolean hasBoardingPass;

  private String type;
  private Integer lowFareAvailableSeats;
  private Boolean lowFare;

  @JsonIgnore private Long originRemoteCode;

  @JsonIgnore private Long destinationRemoteCode;

  @JsonInclude(Include.NON_NULL)
  private RouteDetailsError error;

  private String duration;
  private boolean cached;
}
