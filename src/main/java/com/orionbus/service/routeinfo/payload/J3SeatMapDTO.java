package com.orionbus.service.routeinfo.payload;

import static com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(NON_NULL)
public class J3SeatMapDTO {

  private String label;
  private Map<String, String> prices;
  private Boolean available;
  private Set<String> discounts;
  private J3SeatPositionDTO position;
  private String type;
  private String seatType;
  private Map<String, String> features;
  private Map<String, String> meta;
}
