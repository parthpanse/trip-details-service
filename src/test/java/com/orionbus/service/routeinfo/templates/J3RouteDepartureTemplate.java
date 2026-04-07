package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteDeparture;

public class J3RouteDepartureTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(J3RouteDeparture.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("day", random("0"));
                add("hour", random("12:00"));
              }
            });
  }
}
