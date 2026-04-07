package com.orionbus.service.routeinfo.controller.outbound;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PlaceResponse {
  private Integer id;
  private String name;
  private String slug;
  private String city;
  private String state;
  private String country;
  private String terminal;
  private String terminalAddress;
  private Double latitude;
  private Double longitude;
  private String remoteCode;
}
