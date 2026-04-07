package com.orionbus.service.routeinfo.client.journeys.inbound;

public record RouteScheduleRequest(
    RouteScheduleDateRequest departure, RouteScheduleDateRequest arrival) {

  public static Builder builder() {
    return new Builder();
  }

  public static class Builder {
    private RouteScheduleDateRequest departure;
    private RouteScheduleDateRequest arrival;

    public Builder departure(RouteScheduleDateRequest departure) {
      this.departure = departure;
      return this;
    }

    public Builder arrival(RouteScheduleDateRequest arrival) {
      this.arrival = arrival;
      return this;
    }

    public RouteScheduleRequest build() {
      return new RouteScheduleRequest(departure, arrival);
    }
  }
}
