package com.orionbus.service.routeinfo.payload;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceDTO {

  private Long id;
  @JsonIgnore private Long remoteCode;
  private String name;
  private String slug;
  private String city;
  private String state;
  private String country;
  private String terminal;
}
