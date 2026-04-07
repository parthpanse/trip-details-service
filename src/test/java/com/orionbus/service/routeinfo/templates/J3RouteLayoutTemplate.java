package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayout;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayoutSection;

public class J3RouteLayoutTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(J3RouteLayout.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("section", one(J3RouteLayoutSection.class, "valid"));
              }
            });
  }
}
