package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.PlaceScheduleDTO;
import com.orionbus.service.routeinfo.payload.ScheduleDTO;
import java.time.LocalDateTime;

public class PlaceScheduleDTOTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(PlaceScheduleDTO.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("dateTime", LocalDateTime.now().plusHours(2));
                add("time", random("06:00", "12:30", "18:45"));
                add("scheduleDto", one(ScheduleDTO.class, "valid"));
              }
            });
  }
}
