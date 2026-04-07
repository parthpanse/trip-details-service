package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteArrival;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteDeparture;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteDiscounts;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayout;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteResponse;
import java.math.BigDecimal;
import java.util.GregorianCalendar;
import javax.xml.datatype.DatatypeFactory;

public class J3RouteResponseTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(J3RouteResponse.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("origin", random("18697"));
                try {
                  add(
                      "date",
                      DatatypeFactory.newInstance()
                          .newXMLGregorianCalendar(new GregorianCalendar()));
                } catch (Exception e) {
                  add("date", null);
                }
                add("service", random("40622"));
                add("group", random("GRJCA"));
                add("departure", one(J3RouteDeparture.class, "valid"));
                add("arrival", one(J3RouteArrival.class, "valid"));
                add("company", random("EXPRESSO DO SUL"));
                add("serviceMessage", random("", "Service message"));
                add("destiny", random("14199"));
                add("currency", "R$");
                add("price", random(new BigDecimal("104.89")));
                add("layout", one(J3RouteLayout.class, "valid"));
                add("discounts", one(J3RouteDiscounts.class, "valid"));
              }
            });
  }
}
