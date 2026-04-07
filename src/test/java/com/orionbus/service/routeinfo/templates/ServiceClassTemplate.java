package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.client.journeys.ServiceClass;

public class ServiceClassTemplate implements TemplateLoader {

  @Override
  public void load() {

    Fixture.of(ServiceClass.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("id", random(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L));
                add("name", random("Convencional", "Executivo", "Semi-Leito", "Leito"));
              }
            });
  }
}
