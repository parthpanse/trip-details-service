package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.DiscountDTO;
import com.orionbus.service.routeinfo.payload.RequirementsDTO;
import java.math.BigDecimal;

public class DiscountDTOTemplate implements TemplateLoader {

  @Override
  public void load() {

    Fixture.of(DiscountDTO.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("price", new BigDecimal("110.50"));
                add("percentage", random(50D, 100D));
                add("type", random("ELDERLY", "STUDENT"));
                add("categoryId", random(12, 20, 52));
                add("elderly", random(true, false));
                add("grantingAuthority", random("ANTT", "SPTRANS", "EMTU", "CPTM"));
                add("minimumAgeElderly", random(12, 60));
                add("amount", random(10, 18, 38));
                add("occupiedSeats", random(1, 2));
                add("requirements", one(RequirementsDTO.class, "valid"));
              }
            })
        .addTemplate(
            "ELDERLY",
            new Rule() {
              {
                add("price", new BigDecimal("110.50"));
                add("percentage", random(50D, 100D));
                add("type", "ELDERLY");
                add("categoryId", random(12, 20, 52));
                add("amount", random(1, 2, 38));
                add("requirements", one(RequirementsDTO.class, "valid"));
              }
            })
        .addTemplate(
            "YOUNG_ID",
            new Rule() {
              {
                add("price", new BigDecimal("110.50"));
                add("percentage", random(50D, 100D));
                add("type", "Jovem");
                add("categoryId", random(14, 27, 45));
                add("amount", random(1, 2, 38));
                add("requirements", one(RequirementsDTO.class, "valid"));
              }
            });
  }
}
