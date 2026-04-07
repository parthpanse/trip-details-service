package com.orionbus.service.routeinfo.templates;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.Rule;
import io.com.six2six.fixturefactory.loader.TemplateLoader;
import com.orionbus.service.routeinfo.payload.PlaceDTO;

public class PlaceDTOTemplate implements TemplateLoader {

  @Override
  public void load() {

    Fixture.of(PlaceDTO.class)
        .addTemplate(
            "valid",
            new Rule() {
              {
                add("id", random(1L, 2L));
                add("remoteCode", random(1L, 2L));
                add("name", random("Rio de Janeiro", "Salvador", "Sao Paulo, SP - Tiete"));
                add(
                    "slug",
                    random(
                        "sao-paulo-tiete-sp", "rio-de-janeiro-rj", "salvador-ba", "curitiba-pr"));
                add("city", random("São Paulo", "Curitiba"));
                add("state", random("São Paulo", "Paraná"));
                add("country", "Brazil");
                add("terminal", random("Terminal 1", "Terminal 2"));
              }
            });
  }
}
