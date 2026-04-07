package com.orionbus.service.routeinfo.client.nova.inbound;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class J3RouteDetailsRequest {

  private String uuid;
  private Long origin;
  private Long destination;
  private String service;
  private String date;
  private String group;
  private String connection;
  private Integer clientId;
  private Boolean discount;
}
