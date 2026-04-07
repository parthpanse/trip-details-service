package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryPlace;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItinerarySchedule;

public class J3RouteItineraryScheduleTemplate implements TemplateLoader {
  @Override
  public void load() {
    Fixture.of(J3RouteItinerarySchedule.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("date", random("2024-06-01", "2024-06-02"));
                add("time", random("08:00", "14:30", "22:15"));
                add("place", one(J3RouteItineraryPlace.class, "valid"));
              }
            });
  }
}
