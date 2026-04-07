package com.orionbus.service.routeinfo.controller.outbound;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Requirements {
  private Boolean name;
  private Boolean document;
  private Boolean phone;
  private Boolean dateBirth;
  private Boolean address;
  private Boolean email;
  private Boolean sameDocument;
  private Boolean multipleDiscounts;
  private Boolean youngIdNumber;
  private Boolean freePassNumber;
}
