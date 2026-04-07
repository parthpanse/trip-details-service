package com.orionbus.service.routeinfo.controller.outbound;

import static com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL;

import com.orionbus.service.routeinfo.payload.J3SeatMapDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatMap {
  private String label;
  private Boolean available;

  @JsonInclude(NON_NULL)
  private Set<String> discounts;

  private Position position;

  public static SeatMap valueOf(J3SeatMapDTO novaSeatMapDTO) {
    return new SeatMap(
        novaSeatMapDTO.getLabel(),
        novaSeatMapDTO.getAvailable(),
        novaSeatMapDTO.getDiscounts(),
        Position.valueOf(novaSeatMapDTO.getPosition()));
  }
}
