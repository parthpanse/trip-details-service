package com.orionbus.service.routeinfo.client.journeys.inbound;

public record RouteScheduleDateRequest(String date, String time) {

  public static Builder builder() {
    return new Builder();
  }

  public static class Builder {
    private String date;
    private String time;

    public Builder date(String date) {
      this.date = date;
      return this;
    }

    public Builder time(String time) {
      this.time = time;
      return this;
    }

    public RouteScheduleDateRequest build() {
      return new RouteScheduleDateRequest(date, time);
    }
  }
}
