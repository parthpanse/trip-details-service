package com.orionbus.service.routeinfo.payload;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscountDTO {

  private BigDecimal price;
  private Double percentage;
  private Boolean elderly;
  private Boolean young;
  private Boolean personWithDisability;
  private String grantingAuthority;
  private Integer minimumAgeElderly;
  private String discountName;
  private Integer categoryId;
  private Integer amount;
  private Integer occupiedSeats;
  private Boolean fixed;
  private String type;
  private RequirementsDTO requirements;
}
