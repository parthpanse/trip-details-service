package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.controller.outbound.ScheduleResponse;

public class ScheduleResponseTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(ScheduleResponse.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("id", random(100, 101, 102));
                add("code", random("SC001", "SC002", "SC003"));
                add("description", random("Manhã", "Tarde", "Noite"));
              }
            });
  }
}
