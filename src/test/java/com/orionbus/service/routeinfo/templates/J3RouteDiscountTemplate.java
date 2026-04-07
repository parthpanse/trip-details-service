package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteDiscount;
import java.math.BigDecimal;

public class J3RouteDiscountTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(J3RouteDiscount.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("categoryId", random(1, 0, 20, 25, 52));
                add("type", random("Idoso", "Estudante", "PCD"));
                add("grantingAuthority", "ANTT");
                add("bookedSeats", random("1,2", "3,4"));
                add("percentage", random(50D, 100D));
                add("price", random(new BigDecimal("50"), new BigDecimal("100")));
                add("amount", random(1, 2, 3));
                add("requireName", random(true, false));
                add("requireDocument", random(true, false));
                add("requirePhone", random(true, false));
                add("requireBirthDate", random(true, false));
                add("requireAddress", random(true, false));
                add("requireEmail", random(true, false));
                add("allowSameDocSale", random(true, false));
                add("allowTwoDiscountSale", random(true, false));
              }
            });
  }
}
