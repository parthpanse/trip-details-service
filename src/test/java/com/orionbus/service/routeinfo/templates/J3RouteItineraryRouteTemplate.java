package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryRoute;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItinerarySchedule;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryStop;

public class J3RouteItineraryRouteTemplate implements TemplateLoader {
  @Override
  public void load() {
    Fixture.of(J3RouteItineraryRoute.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("group", random("ABRAN", "SMART", "ANDOR"));
                add("service", random("EXPRESSO", "CONVENCIONAL"));
                add("departure", one(J3RouteItinerarySchedule.class, "valid"));
                add("arrival", one(J3RouteItinerarySchedule.class, "valid"));
                add("transitStops", has(2).of(J3RouteItineraryStop.class, "valid"));
              }
            });
  }
}
