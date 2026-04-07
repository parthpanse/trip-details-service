package com.orionbus.service.routeinfo;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class RouteDetailsServiceApplicationTest {

  @Test
  void contextLoads() {
    RouteDetailsServiceApplication application = new RouteDetailsServiceApplication();
    assertNotNull(application);
  }
}
