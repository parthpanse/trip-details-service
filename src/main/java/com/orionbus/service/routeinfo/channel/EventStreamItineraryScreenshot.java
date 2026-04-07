package com.orionbus.service.routeinfo.channel;

import com.orionbus.service.routeinfo.controller.inbound.RouteItineraryRequest;
import com.orionbus.service.routeinfo.controller.outbound.schedule.RouteItineraryResponse;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EventStreamItineraryScreenshot {
  private List<RouteItineraryRequest> inbound;
  private List<RouteItineraryResponse> outbound;
}
