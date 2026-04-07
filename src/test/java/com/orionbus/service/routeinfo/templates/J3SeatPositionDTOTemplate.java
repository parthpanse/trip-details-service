package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.J3SeatPositionDTO;

public class J3SeatPositionDTOTemplate implements TemplateLoader {

  @Override
  public void load() {

    Fixture.of(J3SeatPositionDTO.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("x", random(0, 1));
                add("y", random(0, 1));
              }
            });
  }
}
