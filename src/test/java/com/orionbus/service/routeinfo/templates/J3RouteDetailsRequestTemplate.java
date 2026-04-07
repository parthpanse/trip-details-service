package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.client.nova.inbound.J3RouteDetailsRequest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class J3RouteDetailsRequestTemplate implements TemplateLoader {

  @Override
  public void load() {

    Fixture.of(J3RouteDetailsRequest.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("uuid", "0c7e541b-6d4d-35cf-b90b-1ebf349c1689");
                add("origin", "1");
                add("destination", "72");
                add("service", "1835");
                add("date", LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                add("group", "STCRZ");
                add("connection", "0");
                add("clientId", random("2", "3"));
                add("discount", random(true, false));
              }
            });
  }
}
