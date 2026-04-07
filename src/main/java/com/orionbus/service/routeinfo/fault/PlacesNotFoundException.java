package com.orionbus.service.routeinfo.fault;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PlacesNotFoundException extends RuntimeException {
  private static final Logger logger = LoggerFactory.getLogger(PlacesNotFoundException.class);

  public PlacesNotFoundException(String message) {
    super(message);
    logger.error(message);
  }
}
