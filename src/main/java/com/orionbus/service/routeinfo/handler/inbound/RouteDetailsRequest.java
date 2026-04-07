package com.orionbus.service.routeinfo.controller.inbound;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RouteDetailsRequest(
    @NotBlank String uuid,
    @NotNull Integer clientId,
    Boolean isLowFare,
    Boolean discount,
    Boolean cached) {

  public Boolean isLowFare() {
    return isLowFare != null && isLowFare;
  }

  public Boolean discount() {
    return discount != null && discount;
  }

  public Boolean cached() {
    return cached != null && cached;
  }
}
