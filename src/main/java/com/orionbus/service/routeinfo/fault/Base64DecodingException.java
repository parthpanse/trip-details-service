package com.orionbus.service.routeinfo.fault;

public class Base64DecodingException extends RuntimeException {
  public Base64DecodingException() {
    super("Error decoding Base64 string.");
  }
}
