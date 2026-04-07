package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryPlace;

public class J3RouteItineraryPlaceTemplate implements TemplateLoader {
  @Override
  public void load() {
    Fixture.of(J3RouteItineraryPlace.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("id", random(Long.class, range(1L, 100L)));
                add("city", random("São Paulo", "Rio de Janeiro", "Curitiba"));
              }
            });
  }
}
