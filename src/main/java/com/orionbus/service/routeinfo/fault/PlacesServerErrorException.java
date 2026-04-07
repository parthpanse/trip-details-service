package com.orionbus.service.routeinfo.fault;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PlacesServerErrorException extends RuntimeException {
  private static final Logger logger = LoggerFactory.getLogger(PlacesServerErrorException.class);

  public PlacesServerErrorException(String message) {
    super(message);
    logger.error(message);
  }
}
