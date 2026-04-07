package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.ScheduleDTO;

public class ScheduleDTOTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(ScheduleDTO.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("date", random("2024-04-30", "2024-05-01"));
                add("time", random("12:30:00", "19:00:00"));
                add("timezon", "UTC-3");
              }
            });
  }
}
