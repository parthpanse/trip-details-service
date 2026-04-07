package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryStopSchedule;

public class J3RouteItineraryStopScheduleTemplate implements TemplateLoader {
  @Override
  public void load() {
    Fixture.of(J3RouteItineraryStopSchedule.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("date", "2024-06-02");
                add("time", "14:30");
              }
            });
  }
}
