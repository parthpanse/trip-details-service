package com.orionbus.service.routeinfo.client.journeys;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TravelCompany {
  private Long id;
  private String name;
  private String logo;
  private String remoteCode;
  private Validation validations;
  private Map<String, String> metadata;
  private Long clientId;
  private String platform;
  private Boolean hasElectronicBoardingPass;
}
