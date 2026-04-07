package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryDTO;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryRoute;

public class J3RouteItineraryDTOTemplate implements TemplateLoader {
  @Override
  public void load() {
    Fixture.of(J3RouteItineraryDTO.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("routes", has(1).of(J3RouteItineraryRoute.class, "valid"));
              }
            });
  }
}
