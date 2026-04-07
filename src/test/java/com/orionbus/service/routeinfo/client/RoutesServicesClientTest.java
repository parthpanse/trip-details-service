package com.orionbus.service.routeinfo.client;

import static com.orionbus.library.json.Json.toJson;
import static java.net.HttpURLConnection.HTTP_INTERNAL_ERROR;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static java.net.HttpURLConnection.HTTP_OK;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.http.HttpHeaders.CONTENT_TYPE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.loader.FixtureFactoryLoader;
import com.orionbus.service.routeinfo.client.journeys.RoutesResponse;
import com.orionbus.service.routeinfo.client.journeys.RoutesServicesClient;
import com.orionbus.service.routeinfo.fault.RouteErrorException;
import com.orionbus.service.routeinfo.fault.RouteNotFoundException;
import java.io.IOException;
import java.time.LocalDateTime;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootTest
class RoutesServicesClientTest {

  @Autowired private WebClient.Builder webClientBuilder;
  private static final String ROUTES_DETAILS_RESOURCE = "/api/v4/journeys/{uuid}";
  private static final String UPDATE_ROUTE_SCHEDULE_RESOURCE = "/api/v4/journeys/{uuid}/schedule";
  private static final String UUID = "16f103f7-263f-3a25-929c-c9b5121567b1";
  private static final Integer CLIENT_ID = 2;

  private MockWebServer mockWebServer;
  private WebClient journeysWebClient;
  private RoutesServicesClient journeysServicesClient;

  @BeforeEach
  void setUp() throws IOException {
    mockWebServer = new MockWebServer();
    mockWebServer.start();
    webClientBuilder.baseUrl(mockWebServer.url("").toString());
    journeysWebClient = webClientBuilder.build();
    journeysServicesClient =
        new RoutesServicesClient(
            ROUTES_DETAILS_RESOURCE, UPDATE_ROUTE_SCHEDULE_RESOURCE, journeysWebClient);
    FixtureFactoryLoader.loadTemplates("com.orionbus.service.routeinfo.templates");
  }

  @AfterEach
  void tearDown() throws IOException {
    mockWebServer.shutdown();
  }

  @Test
  void itShouldReturnAValidRouteResponse() throws InterruptedException {
    mockWebServer.enqueue(
        new MockResponse()
            .setBody(toJson(Fixture.from(RoutesResponse.class).gimme("valid")))
            .addHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE)
            .setResponseCode(HTTP_OK));

    RoutesResponse route = journeysServicesClient.getRouteById(UUID, CLIENT_ID, true, false);

    assertNotNull(route);
    RecordedRequest inbound = mockWebServer.takeRequest();
    assertNotNull(inbound);
  }

  @Test
  void itShouldReturnSuccessOnUpdateRoute() throws InterruptedException {
    mockWebServer.enqueue(new MockResponse().setResponseCode(HTTP_OK));
    LocalDateTime departure = LocalDateTime.now();
    LocalDateTime arrival = departure.plusDays(1);

    journeysServicesClient.asyncUpdateRouteScheduleById(UUID, CLIENT_ID, departure, arrival);

    RecordedRequest inbound = mockWebServer.takeRequest();
    assertNotNull(inbound);
    assertNotNull(inbound.getMethod());
  }

  @Test
  void itShouldThrowARouteNotFoundException() throws InterruptedException {
    mockWebServer.enqueue(
        new MockResponse()
            .addHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE)
            .setResponseCode(HTTP_NOT_FOUND));

    assertThrows(
        RouteNotFoundException.class,
        () -> journeysServicesClient.getRouteById(UUID, CLIENT_ID, true, false));

    RecordedRequest inbound = mockWebServer.takeRequest();
    assertNotNull(inbound);
  }

  @Test
  void itShouldThrowARouteError() throws InterruptedException {
    mockWebServer.enqueue(
        new MockResponse()
            .addHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE)
            .setResponseCode(HTTP_INTERNAL_ERROR));

    assertThrows(
        RouteErrorException.class,
        () -> journeysServicesClient.getRouteById(UUID, CLIENT_ID, true, false));

    RecordedRequest inbound = mockWebServer.takeRequest();
    assertNotNull(inbound);
  }
}
