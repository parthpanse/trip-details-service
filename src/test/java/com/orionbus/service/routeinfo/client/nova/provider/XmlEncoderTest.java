package com.orionbus.service.routeinfo.client.nova.provider;

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class XmlEncoderTest {

  @Test
  void itShouldCreateNewInstance() {
    var xmlEncoder = new XmlEncoder(ISO_8859_1);
    assertNotNull(xmlEncoder);
  }

  @Test
  void itShouldThrowNullPointerExceptionWhenGivenCharsetIsNull() {
    assertThrows(NullPointerException.class, () -> new XmlEncoder(null));
  }

  @Test
  void itShouldEncodeXmlContent() {
    var rawXmlContent =
        """
            <?xml version="1.0" encoding="ISO-8859-1" standalone="yes"?>
            <foo>
                <bar>á 1º  à À ç Ç ã 2ª</bar>
            </foo>
        """;
    var xmlContentEncodedWithUtf8 = new String(rawXmlContent.getBytes(UTF_8), UTF_8);
    var xmlContentEncodedWithIso8859_1 =
        new String(xmlContentEncodedWithUtf8.getBytes(ISO_8859_1), ISO_8859_1);
    var expectedXmlContent =
        xmlContentEncodedWithUtf8.replace("encoding=\"ISO-8859-1\"", "encoding=\"UTF-8\"");

    var xmlContent = XmlEncoder.UTF_8.encode(xmlContentEncodedWithIso8859_1);
    assertEquals(expectedXmlContent, xmlContent);
  }

  @Test
  void itShouldNotEncodeWhenStringIsNull() {
    var xmlContent = XmlEncoder.UTF_8.encode(null);
    assertNull(xmlContent);
  }

  @Test
  void itShouldNotEncodeWhenStringIsNotXmlContent() {
    var xmlContent = "<version=\"1.0\" encoding=\"ISO-8859-1\" standalone=\"yes\">";

    var encodedXmlContent = XmlEncoder.UTF_8.encode(xmlContent);
    assertEquals(xmlContent, encodedXmlContent);
  }
}
