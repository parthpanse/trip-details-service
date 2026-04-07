package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayoutSection;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayoutSectionItem;

public class J3RouteLayoutSectionTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(J3RouteLayoutSection.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("name", random("Unica"));
                add("item", fixture(J3RouteLayoutSectionItem.class, 3, "valid"));
              }
            });
  }
}
