package com.orionbus.service.routeinfo.fault;

public class RouteErrorException extends RuntimeException {
  public RouteErrorException(String message) {
    super(message);
  }
}
