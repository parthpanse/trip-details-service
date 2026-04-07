package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteArrival;

public class J3RouteArrivalTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(J3RouteArrival.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("day", random("0"));
                add("hour", random("19:00"));
              }
            });
  }
}
