package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.controller.outbound.PlaceResponse;

public class PlaceResponseTemplate implements TemplateLoader {

  @Override
  public void load() {
    Fixture.of(PlaceResponse.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("id", random(1, 2, 3));
                add("name", random("Tietê", "Novo Rio", "Curitiba"));
                add("slug", random("sao-paulo-tiete-sp", "rio-de-janeiro-rj", "curitiba-pr"));
                add("city", random("São Paulo", "Rio de Janeiro", "Curitiba"));
                add("state", random("SP", "RJ", "PR"));
                add("country", "BR");
                add("terminal", random("Terminal 1", "Terminal 2"));
                add(
                    "terminalAddress",
                    random("Av. Cruzeiro do Sul, 1800", "Av. Francisco Bicalho, 1"));
                add("latitude", random(-23.511, -22.9035, -25.4284));
                add("longitude", random(-46.6246, -43.2096, -49.2733));
                add("remoteCode", random("001", "002", "003"));
              }
            });
  }
}
