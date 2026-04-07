package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.RequirementsDTO;

public class RequirementsDtoTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(RequirementsDTO.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("name", random(true, false));
                add("document", random(true, false));
                add("phone", random(true, false));
                add("dateBirth", random(true, false));
                add("address", random(true, false));
                add("email", random(true, false));
                add("sameDocument", random(true, false));
                add("multipleDiscounts", random(true, false));
                add("youngIdNumber", random(true, false));
                add("freePassNumber", random(true, false));
              }
            });
  }
}
