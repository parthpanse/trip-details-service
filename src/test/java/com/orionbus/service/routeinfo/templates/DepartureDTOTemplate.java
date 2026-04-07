package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.PlaceScheduleDTO;
import com.orionbus.service.routeinfo.payload.ScheduleDTO;
import java.time.LocalDateTime;

public class DepartureDTOTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(PlaceScheduleDTO.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("dateTime", LocalDateTime.now());
                add("time", random("18:00", "19:00"));
                add("scheduleDto", one(ScheduleDTO.class, "valid"));
              }
            });
  }
}
