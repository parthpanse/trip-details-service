package com.orionbus.service.routeinfo.controller.outbound;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Discount {
  private BigDecimal price;
  private Double percentage;
  private String type;
  private Integer categoryId;
  private Boolean elderly;
  private Boolean young;
  private Boolean personWithDisability;
  private String grantingAuthority;
  private Integer minimumAgeElderly;
  private Integer availableSeats;
  private Integer amount;
  private Integer occupiedSeats;
  private Boolean fixed;
  private Requirements requirements;
}
