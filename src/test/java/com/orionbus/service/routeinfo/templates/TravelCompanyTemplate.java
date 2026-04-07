package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.client.journeys.TravelCompany;
import com.orionbus.service.routeinfo.client.journeys.Validation;
import java.util.Map;

public class TravelCompanyTemplate implements TemplateLoader {

  @Override
  public void load() {

    Fixture.of(TravelCompany.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("id", random(1L, 2L, 3L));
                add("name", random("Cometa", "Garcia"));
                add("logo", "logo.png");
                add("remoteCode", random("1", "2"));
                add("validations", random(new Validation(true), new Validation(false)));
                add("metadata", random(Map.of("k1", "value 1"), Map.of("k2", "value 2")));
                add("clientId", random(1L, 2L, 3L));
                add("platform", random("Desktop", "App"));
              }
            });
  }
}
