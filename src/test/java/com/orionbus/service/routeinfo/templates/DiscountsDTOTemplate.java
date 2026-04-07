package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.DiscountDTO;
import com.orionbus.service.routeinfo.payload.DiscountsDTO;
import java.util.Map;

public class DiscountsDTOTemplate implements TemplateLoader {

  @Override
  public void load() {

    Fixture.of(DiscountsDTO.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add(
                    "seats",
                    random(
                        Map.of("ELDERLY", one(DiscountDTO.class, "ELDERLY")),
                        Map.of("YOUNG", one(DiscountDTO.class, "valid"))));
              }
            });
  }
}
