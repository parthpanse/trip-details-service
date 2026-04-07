package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryStop;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryStopPlace;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryStopSchedule;

public class J3RouteItineraryStopTemplate implements TemplateLoader {
  @Override
  public void load() {
    Fixture.of(J3RouteItineraryStop.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("duration", random("00:30", "01:15", "02:00"));
                add("departure", one(J3RouteItineraryStopSchedule.class, "valid"));
                add("arrival", one(J3RouteItineraryStopSchedule.class, "valid"));
                add("place", one(J3RouteItineraryStopPlace.class, "valid"));
              }
            });
  }
}
