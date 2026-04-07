package com.orionbus.service.routeinfo.controller.outbound;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TravelCompanyResponse {
  private String id;
  private String name;
  private String logo;
  private String remoteCode;
  private ValidationResponse validations;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private String slug;

  @JsonIgnore private Long clientId;

  @JsonIgnore private String platform;

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class ValidationResponse {
    private boolean uniquePassengerNameAndDocument;
  }
}
