package com.orionbus.service.routeinfo.fault;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PlaceRemoteCodeErrorException extends RuntimeException {
  private static final Logger logger = LoggerFactory.getLogger(PlaceRemoteCodeErrorException.class);

  public PlaceRemoteCodeErrorException(String message) {
    super(message);
    logger.error(message);
  }
}
