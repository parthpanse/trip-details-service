package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayoutSectionItem;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayoutSectionItemSeat;

public class J3RouteLayoutSectionItemTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(J3RouteLayoutSectionItem.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("x", random(1, 0));
                add("y", random(1, 0));
                add("seat", one(J3RouteLayoutSectionItemSeat.class, "valid"));
              }
            });
  }
}
