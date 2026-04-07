package com.orionbus.service.routeinfo.observing.entity;

import com.orionbus.service.routeinfo.client.nova.inbound.J3RouteDetailsRequest;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
public class J3SearchMetric {

  private J3RouteDetailsRequest inbound;
  private String message;
}
