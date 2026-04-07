package com.orionbus.service.routeinfo.fault;

public class RouteNotFoundException extends RuntimeException {
  public RouteNotFoundException(String message) {
    super(message);
  }
}
