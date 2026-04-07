package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryStopPlace;

public class J3RouteItineraryStopPlaceTemplate implements TemplateLoader {
  @Override
  public void load() {
    Fixture.of(J3RouteItineraryStopPlace.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("name", random("Rodoviária Tietê", "Rodoviária Novo Rio", "Terminal Barão"));
              }
            });
  }
}
