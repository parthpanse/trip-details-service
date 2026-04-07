package com.orionbus.service.routeinfo.controller.outbound;

import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteDetailsError {
  private LocalDateTime timestamp;
  private String message;
  private int status;
  private String stackTrace;
  private String transactionId;
}
