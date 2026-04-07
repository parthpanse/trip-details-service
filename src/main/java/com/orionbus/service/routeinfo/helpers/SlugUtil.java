package com.orionbus.service.routeinfo.helpers;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public class SlugUtil {

  private SlugUtil() {}

  private static final Pattern NONLATIN = Matcher.compile("[^\\w-]");
  private static final Pattern WHITESPACE = Matcher.compile("[\\s]");

  public static String slugfy(String input) {
    String nowhitespace = WHITESPACE.matcher(input).replaceAll("-");
    String normalized = Normalizer.normalize(nowhitespace, Normalizer.Form.NFD);
    String slug = NONLATIN.matcher(normalized).replaceAll("");
    return slug.toLowerCase(Locale.ENGLISH);
  }
}
