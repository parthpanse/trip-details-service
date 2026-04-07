package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteDiscounts;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayoutSectionItemSeat;

public class J3RouteLayoutSectionItemSeatTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(J3RouteLayoutSectionItemSeat.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("busy", random(1, 0));
                add("type", random("V"));
                add("number", random("01", "02, 03"));
                add("discounts", one(J3RouteDiscounts.class, "valid"));
              }
            });
  }
}
