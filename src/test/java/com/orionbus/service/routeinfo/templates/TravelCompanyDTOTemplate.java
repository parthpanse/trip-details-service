package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.TravelCompanyDTO;
import java.util.Map;

public class TravelCompanyDTOTemplate implements TemplateLoader {

  @Override
  public void load() {

    Fixture.of(TravelCompanyDTO.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("id", random("1", "2"));
                add("name", random("Cometa", "Garcia"));
                add("slug", random("sp", "rj"));
                add("logo", "logo.png");
                add("remoteCode", random("1", "2"));
                add("metadata", random(Map.of("k1", "value 1"), Map.of("k2", "value 2")));
              }
            });
  }
}
