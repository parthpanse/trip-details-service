package com.orionbus.service.routeinfo.client;

import static jakarta.xml.bind.Marshaller.JAXB_FORMATTED_OUTPUT;
import static java.lang.Boolean.TRUE;
import static java.time.format.DateTimeFormatter.ISO_LOCAL_DATE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.http.HttpHeaders.CONTENT_TYPE;
import static org.springframework.http.MediaType.APPLICATION_XML_VALUE;

import com.orionbus.service.routeinfo.client.nova.J3ServiceClient;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteArrival;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteDeparture;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayout;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayoutSection;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayoutSectionItem;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayoutSectionItemSeat;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteResponse;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteResponseError;
import com.orionbus.service.routeinfo.client.nova.inbound.J3RouteDetailsRequest;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryDTO;
import com.orionbus.service.routeinfo.fault.J3ErrorException;
import com.orionbus.service.routeinfo.observing.JsonLogSerializer;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import java.io.IOException;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.GregorianCalendar;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
class J3ServiceClientTest {

  @Autowired private WebClient.Builder webClientBuilder;

  private static final String J3_SERVICE_NAME = "serviceName";
  private static final String J3_RESOURCE_BASE = "/resource";
  private static final String J3_ITINERARY_RESOURCE_BASE = "/resource";
  private static final String SERVICE_NUMBER = "SERVICE_NUMBER";
  private static final String GROUP = "GROUP";
  private static final Long ORIGIN = 1L;
  private static final Long DESTINATION = 3L;
  private static MockWebServer mockWebServer;
  private final LocalDate currentLocalDate = LocalDate.now();

  private J3ServiceClient novaServiceClient;

  @BeforeAll
  static void setUp() throws IOException {
    mockWebServer = new MockWebServer();
    mockWebServer.start();
  }

  @AfterAll
  static void tearDown() throws IOException {
    mockWebServer.shutdown();
  }

  @BeforeEach
  void beforeEach() {
    webClientBuilder.baseUrl(mockWebServer.url("").toString());
    var webClient = webClientBuilder.build();
    novaServiceClient =
        new J3ServiceClient(
            J3_SERVICE_NAME, J3_RESOURCE_BASE, J3_ITINERARY_RESOURCE_BASE, webClient, 1, 10);
  }

  @Test
  void shouldReturnValidItineraryDTO() {
    String json = "{\"routes\":[{\"group\":\"A\"}]}";
    mockWebServer.enqueue(
        new MockResponse()
            .setBody(json)
            .setResponseCode(200)
            .addHeader("Content-Type", "application/json"));

    J3RouteItineraryDTO payload = novaServiceClient.getRouteItinerary("1", "2", "S", "G", "2024-06-01");
    assertNotNull(payload);
    assertNotNull(payload.getRoutes());
    assertFalse(payload.getRoutes().isEmpty());
  }

  @Test
  void shouldReturnEmptyDTOOn4xx() {
    mockWebServer.enqueue(new MockResponse().setResponseCode(404));
    J3RouteItineraryDTO payload = novaServiceClient.getRouteItinerary("1", "2", "S", "G", "2024-06-01");
    assertNotNull(payload);
    assertNull(payload.getRoutes());
  }

  @Test
  void shouldThrowExceptionOn5xx() {
    mockWebServer.enqueue(new MockResponse().setResponseCode(500));
    assertThrows(
        RuntimeException.class,
        () -> novaServiceClient.getRouteItinerary("1", "2", "S", "G", "2024-06-01"));
  }

  @Test
  void itShouldReturnAValidRouteResponse()
      throws DatatypeConfigurationException, JAXBException, InterruptedException {
    var novaRouteResponse = buildJ3RouteResponse();
    var xmlContent = convertObjectToXmlString(J3RouteResponse.class, novaRouteResponse);

    mockWebServer.enqueue(
        new MockResponse().setBody(xmlContent).addHeader(CONTENT_TYPE, APPLICATION_XML_VALUE));

    var inbound = buildJ3RouteDetailsRequest();

    var novaRouteDetailsDTO = novaServiceClient.getRouteDetailsWithRetries(inbound);

    var recordedRequest = mockWebServer.takeRequest();

    var expectedPath =
        "%s?op=viagem&origem=%s&destino=%s&servico=%s&data=%s&grupo=%s&conexao=%s&clientId=%s&gratuity=%s"
            .formatted(
                J3_RESOURCE_BASE,
                inbound.getOrigin(),
                inbound.getDestination(),
                inbound.getService(),
                inbound.getDate(),
                inbound.getGroup(),
                inbound.getConnection(),
                inbound.getClientId(),
                inbound.getDiscount());

    assertEquals(expectedPath, recordedRequest.getPath());
    assertNotNull(novaRouteDetailsDTO);
  }

  @Test
  void itShouldThrowExceptionWhenTheResponseIsNull() {
    mockWebServer.enqueue(new MockResponse().addHeader(CONTENT_TYPE, APPLICATION_XML_VALUE));
    var novaRouteDetailsRequest = buildJ3RouteDetailsRequest();

    var novaErrorException =
        assertThrows(
            J3ErrorException.class,
            () -> novaServiceClient.getRouteDetailsWithRetries(novaRouteDetailsRequest));

    assertEquals("J3 outbound is null", novaErrorException.getMessage());
  }

  @Test
  void itShouldThrowExceptionWhenTheResponseIsBlank() {
    mockWebServer.enqueue(
        new MockResponse().setBody(" ").addHeader(CONTENT_TYPE, APPLICATION_XML_VALUE));
    var novaRouteDetailsRequest = buildJ3RouteDetailsRequest();

    var novaErrorException =
        assertThrows(
            J3ErrorException.class,
            () -> novaServiceClient.getRouteDetailsWithRetries(novaRouteDetailsRequest));

    assertTrue(novaErrorException.getMessage().contains("J3 outbound is empty"));
  }

  @Test
  void itShouldThrowExceptionWhenTheResponseIsError() throws JAXBException {
    var novaRouteDetailsRequest = buildJ3RouteDetailsRequest();
    var novaRouteResponseError = buildJ3RouteResponseError();
    var xmlContent = convertObjectToXmlString(J3RouteResponseError.class, novaRouteResponseError);

    mockWebServer.enqueue(
        new MockResponse().setBody(xmlContent).addHeader(CONTENT_TYPE, APPLICATION_XML_VALUE));

    var novaErrorException =
        assertThrows(
            J3ErrorException.class,
            () -> novaServiceClient.getRouteDetailsWithRetries(novaRouteDetailsRequest));

    assertTrue(novaErrorException.getMessage().contains("MESSAGE"));
  }

  @Test
  void itShouldLogRetriesAndThrowExceptionWhenMaxRetriesAreExhausted() {
    var novaRouteDetailsRequest = buildJ3RouteDetailsRequest();

    mockWebServer.enqueue(
        new MockResponse().addHeader("Content-Type", "application/xml").setResponseCode(500));

    J3ErrorException fault =
        assertThrows(
            J3ErrorException.class,
            () -> novaServiceClient.getRouteDetailsWithRetries(novaRouteDetailsRequest));

    assertEquals("Max retries reached", fault.getMessage());
  }

  @Test
  void itShouldThrowExceptionWhenXmlIsEmpty() {
    mockWebServer.enqueue(
        new MockResponse().setBody(" ").addHeader(CONTENT_TYPE, APPLICATION_XML_VALUE));

    var inbound = buildJ3RouteDetailsRequest();

    var fault =
        assertThrows(
            J3ErrorException.class, () -> novaServiceClient.getRouteDetailsWithRetries(inbound));

    assertTrue(fault.getMessage().contains("J3 outbound is empty"));
  }

  @Test
  void itShouldThrowExceptionWhenXmlError() {
    mockWebServer.enqueue(
        new MockResponse().setBody("<error>").addHeader(CONTENT_TYPE, APPLICATION_XML_VALUE));

    var inbound = buildJ3RouteDetailsRequest();

    var fault =
        assertThrows(
            J3ErrorException.class, () -> novaServiceClient.getRouteDetailsWithRetries(inbound));

    assertTrue(fault.getMessage().contains("Error parsing J3 outbound"));
  }

  @Test
  void itShouldHandleErrorTagInXmlResponse() throws JsonProcessingException {
    var novaRouteDetailsRequest = buildJ3RouteDetailsRequest();

    String errorXml =
        """
      <?xml version="1.0" encoding="ISO-8859-1" standalone="yes"?>
      <error id="4" mensagem="SERVICO NAO EXISTE" requisicaoTransacao="GDS5axq3r-sadf-4543-asdf-asd7asdf435"/>
      """;

    mockWebServer.enqueue(
        new MockResponse().setBody(errorXml).addHeader(CONTENT_TYPE, APPLICATION_XML_VALUE));

    J3ErrorException fault =
        assertThrows(
            J3ErrorException.class,
            () -> novaServiceClient.getRouteDetailsWithRetries(novaRouteDetailsRequest));

    String message = fault.getMessage();
    assertNotNull(message);

    var objectMapper = new ObjectMapper();
    var jsonNode = objectMapper.readTree(message);

    assertTrue(jsonNode.has("message"));
    assertTrue(jsonNode.has("inbound"));
    assertTrue(jsonNode.get("message").asText().contains("SERVICO NAO EXISTE"));
  }

  @Test
  void itShouldHandleNullLogSerializer() {
    var novaRouteDetailsRequest = buildJ3RouteDetailsRequest();

    String errorXml =
        """
            <?xml version="1.0" encoding="ISO-8859-1" standalone="yes"?>
            <error id="4" mensagem="SERVICO NAO EXISTE"/>
            """;

    mockWebServer.enqueue(
        new MockResponse().setBody(errorXml).addHeader(CONTENT_TYPE, APPLICATION_XML_VALUE));

    try (MockedStatic<JsonLogSerializer> mocked = Mockito.mockStatic(JsonLogSerializer.class)) {
      mocked.when(() -> JsonLogSerializer.serialize(any())).thenReturn(null);

      J3ErrorException fault =
          assertThrows(
              J3ErrorException.class,
              () -> novaServiceClient.getRouteDetailsWithRetries(novaRouteDetailsRequest));

      assertEquals("SERVICO NAO EXISTE", fault.getMessage());
    }
  }

  @Test
  void itShouldLogAndThrowExceptionWhenMaxRetriesAreExhausted() {
    var novaRouteDetailsRequest = buildJ3RouteDetailsRequest();

    for (int i = 0; i < 3; i++) {
      mockWebServer.enqueue(
          new MockResponse().addHeader(CONTENT_TYPE, APPLICATION_XML_VALUE).setResponseCode(500));
    }

    J3ErrorException fault =
        assertThrows(
            J3ErrorException.class,
            () -> novaServiceClient.getRouteDetailsWithRetries(novaRouteDetailsRequest));

    assertEquals("Max retries reached", fault.getMessage());
  }

  @Test
  void itShouldThrowExceptionWhenXmlIsMalformed() {
    var novaRouteDetailsRequest = buildJ3RouteDetailsRequest();

    String malformedXml = "<invalid><unclosed>";

    mockWebServer.enqueue(
        new MockResponse().setBody(malformedXml).addHeader(CONTENT_TYPE, APPLICATION_XML_VALUE));

    var fault =
        assertThrows(
            J3ErrorException.class,
            () -> novaServiceClient.getRouteDetailsWithRetries(novaRouteDetailsRequest));

    assertNotNull(fault);
  }

  @Test
  void itShouldThrowExceptionWhenXmlContainsErrorTag() {
    String errorXml =
        """
            <?xml version="1.0" encoding="ISO-8859-1" standalone="yes"?>
            <error id="4" mensagem="SERVICO NAO EXISTE"/>
            """;

    mockWebServer.enqueue(
        new MockResponse().setBody(errorXml).addHeader(CONTENT_TYPE, APPLICATION_XML_VALUE));

    var inbound = buildJ3RouteDetailsRequest();

    var fault =
        assertThrows(
            J3ErrorException.class, () -> novaServiceClient.getRouteDetailsWithRetries(inbound));

    assertTrue(fault.getMessage().contains("SERVICO NAO EXISTE"));
  }

  @Test
  void itShouldPassValidationWhenXmlIsValidAndWithoutErrorTag() throws Exception {
    var novaRouteResponse = buildJ3RouteResponse();
    var validXml = convertObjectToXmlString(J3RouteResponse.class, novaRouteResponse);

    mockWebServer.enqueue(
        new MockResponse().setBody(validXml).addHeader(CONTENT_TYPE, APPLICATION_XML_VALUE));

    var inbound = buildJ3RouteDetailsRequest();

    var outbound = novaServiceClient.getRouteDetailsWithRetries(inbound);

    assertNotNull(outbound);
  }

  @Test
  void itShouldEnterBothIfsInValidateXml() {
    var inbound = buildJ3RouteDetailsRequest();

    String errorXml =
        """
            <?xml version="1.0" encoding="ISO-8859-1" standalone="yes"?>
            <error id="4" mensagem="VALIDATION ERROR TEST"/>
            """;

    mockWebServer.enqueue(
        new MockResponse().setBody(errorXml).addHeader(CONTENT_TYPE, APPLICATION_XML_VALUE));

    var fault =
        assertThrows(
            J3ErrorException.class, () -> novaServiceClient.getRouteDetailsWithRetries(inbound));

    assertTrue(fault.getMessage().contains("VALIDATION ERROR TEST"));
  }

  @Test
  void itShouldCoverBothIfsOfValidateXmlSeparately() {
    var inbound = buildJ3RouteDetailsRequest();

    mockWebServer.enqueue(
        new MockResponse().setBody(" ").addHeader(CONTENT_TYPE, APPLICATION_XML_VALUE));

    var emptyXmlException =
        assertThrows(
            J3ErrorException.class, () -> novaServiceClient.getRouteDetailsWithRetries(inbound));
    assertTrue(emptyXmlException.getMessage().contains("J3 outbound is empty"));

    String errorXml =
        """
            <?xml version="1.0" encoding="ISO-8859-1" standalone="yes"?>
            <error id="4" mensagem="SERVICO NAO EXISTE"/>
            """;

    mockWebServer.enqueue(
        new MockResponse().setBody(errorXml).addHeader(CONTENT_TYPE, APPLICATION_XML_VALUE));

    var errorXmlException =
        assertThrows(
            J3ErrorException.class, () -> novaServiceClient.getRouteDetailsWithRetries(inbound));
    assertTrue(errorXmlException.getMessage().contains("SERVICO NAO EXISTE"));
  }

  private J3RouteDetailsRequest buildJ3RouteDetailsRequest() {
    return new J3RouteDetailsRequest(
        "8ce28c31-a445-46b6-a2a1-b03e5c039fb5",
        ORIGIN,
        DESTINATION,
        SERVICE_NUMBER,
        currentLocalDate.format(ISO_LOCAL_DATE),
        GROUP,
        "1",
        1,
        false);
  }

  private J3RouteResponse buildJ3RouteResponse() throws DatatypeConfigurationException {
    var gregorianCalendar =
        new GregorianCalendar(
            currentLocalDate.getYear(),
            currentLocalDate.getMonthValue() - 1,
            currentLocalDate.getDayOfMonth());
    var xmlGregorianCalendar =
        DatatypeFactory.newInstance().newXMLGregorianCalendar(gregorianCalendar);

    var novaRouteResponse = new J3RouteResponse();
    novaRouteResponse.setDate(xmlGregorianCalendar);
    novaRouteResponse.setService(SERVICE_NUMBER);
    novaRouteResponse.setGroup(GROUP);
    novaRouteResponse.setExtra("");
    novaRouteResponse.setDeparture(buildJ3RouteDeparture());
    novaRouteResponse.setArrival(buildJ3RouteArrival());
    novaRouteResponse.setCompany("COMPANY");
    novaRouteResponse.setServiceMessage("");
    novaRouteResponse.setDestiny(String.valueOf(DESTINATION));
    novaRouteResponse.setCurrency("R$");
    novaRouteResponse.setPrice(BigDecimal.TEN);
    novaRouteResponse.setLayout(buildJ3RouteLayout());

    return novaRouteResponse;
  }

  private J3RouteDeparture buildJ3RouteDeparture() {
    var novaRouteDeparture = new J3RouteDeparture();
    novaRouteDeparture.setDay(0);
    novaRouteDeparture.setHour("08:00");

    return novaRouteDeparture;
  }

  private J3RouteArrival buildJ3RouteArrival() {
    var novaRouteArrival = new J3RouteArrival();
    novaRouteArrival.setDay("0");
    novaRouteArrival.setHour("10:00");

    return novaRouteArrival;
  }

  private J3RouteLayout buildJ3RouteLayout() {
    var novaRouteLayout = new J3RouteLayout();
    novaRouteLayout.setSection(buildJ3RouteLayoutSection());

    return novaRouteLayout;
  }

  private J3RouteLayoutSection buildJ3RouteLayoutSection() {
    var novaRouteLayoutSection = new J3RouteLayoutSection();
    novaRouteLayoutSection.setItem(Collections.singletonList(buildJ3RouteLayoutSectionItem()));

    return novaRouteLayoutSection;
  }

  private J3RouteLayoutSectionItem buildJ3RouteLayoutSectionItem() {
    var novaRouteLayoutSectionItem = new J3RouteLayoutSectionItem();
    novaRouteLayoutSectionItem.setX(1);
    novaRouteLayoutSectionItem.setY(1);
    novaRouteLayoutSectionItem.setZ(1);
    novaRouteLayoutSectionItem.setSeat(buildJ3RouteLayoutSectionItemSeat());

    return novaRouteLayoutSectionItem;
  }

  private J3RouteLayoutSectionItemSeat buildJ3RouteLayoutSectionItemSeat() {
    var novaRouteLayoutSectionItemSeat = new J3RouteLayoutSectionItemSeat();
    novaRouteLayoutSectionItemSeat.setBusy(0);

    return novaRouteLayoutSectionItemSeat;
  }

  private J3RouteResponseError buildJ3RouteResponseError() {
    var novaRouteResponseError = new J3RouteResponseError();
    novaRouteResponseError.setId("ID");
    novaRouteResponseError.setMessage("MESSAGE");
    novaRouteResponseError.setTransactionId("TRANSACTION_ID");

    return novaRouteResponseError;
  }

  private <T> String convertObjectToXmlString(Class<T> klass, Object object) throws JAXBException {
    var jaxbContext = JAXBContext.newInstance(klass);
    var jaxbMarshaller = jaxbContext.createMarshaller();
    jaxbMarshaller.setProperty(JAXB_FORMATTED_OUTPUT, TRUE);
    var stringWriter = new StringWriter();
    jaxbMarshaller.marshal(object, stringWriter);

    return stringWriter.toString();
  }
}
