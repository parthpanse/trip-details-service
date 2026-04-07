package com.orionbus.service.routeinfo.fault;

public class J3ServiceClientNotFoundException extends RuntimeException {
  public J3ServiceClientNotFoundException() {
    super("J3 Service Client not found");
  }
}
