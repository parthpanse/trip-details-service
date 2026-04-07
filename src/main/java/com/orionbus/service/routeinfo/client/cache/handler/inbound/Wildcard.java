package com.orionbus.service.routeinfo.client.cache.controller.inbound;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import lombok.Data;

@Data
public class Wildcard implements Serializable {
  @NotBlank private String pattern;
}
