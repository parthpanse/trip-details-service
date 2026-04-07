package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteDiscount;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteDiscounts;

public class J3RouteDiscountsTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(J3RouteDiscounts.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("discount", fixture(J3RouteDiscount.class, 3, "valid"));
              }
            });
  }
}
