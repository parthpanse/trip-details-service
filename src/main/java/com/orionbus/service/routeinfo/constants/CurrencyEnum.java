package com.orionbus.service.routeinfo.constants;

public enum CurrencyEnum {
  BRAZIL("BRL");

  private final String code;

  CurrencyEnum(String code) {
    this.code = code;
  }

  public String getCode() {
    return code;
  }
}
