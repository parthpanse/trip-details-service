package com.orionbus.service.routeinfo.transformer;

import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayoutSectionItem;
import com.orionbus.service.routeinfo.payload.J3SeatMapDTO;
import com.orionbus.service.routeinfo.payload.J3SeatPositionDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.util.CollectionUtils;

public class J3SeatMapMapper {

  private J3SeatMapMapper() throws IllegalAccessException {
    throw new IllegalAccessException();
  }

  public static J3SeatMapDTO from(
      J3RouteLayoutSectionItem novaRouteLayoutSectionItem, J3SeatPositionDTO novaSeatPositionDTO) {
    return J3SeatMapDTO.builder()
        .label(novaRouteLayoutSectionItem.getSeat().getNumber())
        .available(novaRouteLayoutSectionItem.getSeat().isBusy())
        .discounts(getDiscounts(novaRouteLayoutSectionItem))
        .position(novaSeatPositionDTO)
        .build();
  }

  private static Set<String> getDiscounts(J3RouteLayoutSectionItem novaRouteLayoutSectionItem) {
    if (novaRouteLayoutSectionItem.getSeat().getDiscounts() != null
        && !CollectionUtils.isEmpty(
            novaRouteLayoutSectionItem.getSeat().getDiscounts().getDiscount())) {
      return novaRouteLayoutSectionItem.getSeat().getDiscounts().getDiscount().stream()
          .map(J3RouteDetailsDiscountMapper::getDiscountName)
          .collect(Collectors.toSet());
    }
    return Set.of();
  }
}
