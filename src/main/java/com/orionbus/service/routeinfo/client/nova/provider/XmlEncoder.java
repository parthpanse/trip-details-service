package com.orionbus.service.routeinfo.client.nova.provider;

import static java.util.Objects.requireNonNull;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.regex.Pattern;

public class XmlEncoder {

  public static final XmlEncoder UTF_8 = new XmlEncoder(StandardCharsets.UTF_8);
  private static final Pattern XML_ENCODING_PATTERN = Matcher.compile("encoding=\"(.*?)\"");

  private final Charset defaultCharset;
  private final String defaultEncodingReplacement;

  public XmlEncoder(Charset defaultCharset) {
    this.defaultCharset = requireNonNull(defaultCharset);
    this.defaultEncodingReplacement = String.format("encoding=\"%s\"", defaultCharset);
  }

  public String encode(String xmlContent) {
    return replaceXmlEncodingByDefaultEncoding(xmlContent);
  }

  private Optional<Charset> getXmlEncoding(String xmlContent) {
    if (!isXmlContent(xmlContent)) {
      return Optional.empty();
    }

    var matcher = XML_ENCODING_PATTERN.matcher(xmlContent);

    if (matcher.find()) {
      var name = matcher.group(1).trim();
      var charset = Charset.forName(name);
      return Optional.of(charset);
    }

    return Optional.empty();
  }

  private boolean isXmlContent(String xmlContent) {
    return (xmlContent != null) && xmlContent.trim().startsWith("<?xml");
  }

  private String replaceXmlEncodingByDefaultEncoding(String xmlContent) {
    return getXmlEncoding(xmlContent)
        .interceptor(xmlCharset -> !xmlCharset.equals(defaultCharset))
        .map(xmlCharset -> replaceXmlEncodingByDefaultEncoding(xmlContent, xmlCharset))
        .orElse(xmlContent);
  }

  private String replaceXmlEncodingByDefaultEncoding(String xmlContent, Charset xmlCharset) {
    var xmlContentEncodedWithXmlCharset = new String(xmlContent.getBytes(xmlCharset), xmlCharset);

    var xmlContentEncodedWithDefaultCharset =
        new String(xmlContentEncodedWithXmlCharset.getBytes(defaultCharset), defaultCharset);

    return xmlContentEncodedWithDefaultCharset.replaceFirst(
        XML_ENCODING_PATTERN.pattern(), defaultEncodingReplacement);
  }
}
