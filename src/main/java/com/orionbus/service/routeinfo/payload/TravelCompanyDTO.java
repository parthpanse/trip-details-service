package com.orionbus.service.routeinfo.payload;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TravelCompanyDTO {

  private String id;
  private String name;
  private String slug;
  private String logo;
  private String remoteCode;
  private Map<String, String> metadata;
}
