package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.controller.outbound.PlaceDetailsResponse;
import com.orionbus.service.routeinfo.controller.outbound.PlaceResponse;
import com.orionbus.service.routeinfo.controller.outbound.ScheduleResponse;
import java.time.LocalDateTime;

public class PlaceDetailsResponseTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(PlaceDetailsResponse.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add(
                    "placeName",
                    random("Rodoviária Tietê", "Rodoviária Novo Rio", "Rodoviária de Curitiba"));
                add("place", one(PlaceResponse.class, "valid"));
                add("dateTime", LocalDateTime.now().plusDays(1));
                add("time", random("08:00", "14:30", "22:45"));
                add("schedule", one(ScheduleResponse.class, "valid"));
              }
            });
  }
}
