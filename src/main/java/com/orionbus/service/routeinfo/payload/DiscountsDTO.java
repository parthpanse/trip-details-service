package com.orionbus.service.routeinfo.payload;

import java.util.HashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscountsDTO {
  private Map<String, DiscountDTO> seats = new HashMap<>();

  public void addFixedSeatDiscount(DiscountDTO discountDTO) {
    discountDTO.setFixed(true);
    addDiscount(discountDTO, seats);
  }

  public void addFreeSeatDiscount(DiscountDTO discountDTO) {
    discountDTO.setFixed(false);
    addDiscount(discountDTO, seats);
  }

  private void addDiscount(DiscountDTO discountDTO, Map<String, DiscountDTO> discountDTOMap) {
    discountDTOMap.putIfAbsent(discountDTO.getDiscountName(), discountDTO);
    var existingDiscount = discountDTOMap.get(discountDTO.getDiscountName());
    if (discountDTO.getPercentage() > existingDiscount.getPercentage()) {
      discountDTOMap.put(discountDTO.getDiscountName(), discountDTO);
    }
  }
}
