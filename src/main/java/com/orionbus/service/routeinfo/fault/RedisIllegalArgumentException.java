package com.orionbus.service.routeinfo.fault;

public class RedisIllegalArgumentException extends RuntimeException {
  public RedisIllegalArgumentException(String message) {
    super(message);
  }
}
