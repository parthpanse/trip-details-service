package com.orionbus.service.routeinfo.config;

import static org.springframework.http.HttpMethod.GET;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ChallengeResponseParser {

  private static final String REALM_KEY = "realm";
  private static final String NONCE_KEY = "nonce";
  private static final String QOP_KEY = "qop";
  private static final String KEY_NOT_FOUND_IN_CHALLENGE_MESSAGE = "Key not found in challenge: ";
  private final String novaClientUsername;
  private final String novaClientPassword;

  public ChallengeResponseParser(
      @Value("${nova.client.username}") String novaClientUsername,
      @Value("${nova.client.password}") String novaClientPassword) {
    this.novaClientUsername = novaClientUsername;
    this.novaClientPassword = novaClientPassword;
  }

  public String parseChallenge(String challenge, String query) throws NoSuchAlgorithmException {
    var realm = getValueFromChallenge(challenge, REALM_KEY);
    var nonce = getValueFromChallenge(challenge, NONCE_KEY);
    var qop = getValueFromChallenge(challenge, QOP_KEY);

    var credentialsHash = calculateCredentialsHash(novaClientUsername, realm, novaClientPassword);
    var uriHash = calculateUriHash(GET.name(), query);

    var outbound = calculateResponseDigest(credentialsHash, nonce, uriHash, qop);

    return "Digest username=\""
        + novaClientUsername
        + "\", realm=\""
        + realm
        + "\", nonce=\""
        + nonce
        + "\", uri=\""
        + query
        + "\", qop="
        + qop
        + ", nc=00000001, cnonce=\"1a4e003f\""
        + ", outbound=\""
        + outbound
        + "\"";
  }

  private String calculateResponseDigest(String ha1, String nonce, String ha2, String qop)
      throws NoSuchAlgorithmException {
    String data = ha1 + ":" + nonce + ":00000001:1a4e003f:" + qop + ":" + ha2;
    return toHexString(encodeMD5(data));
  }

  private String calculateCredentialsHash(String username, String realm, String password)
      throws NoSuchAlgorithmException {
    String data = username + ":" + realm + ":" + password;
    return toHexString(encodeMD5(data));
  }

  private String calculateUriHash(String method, String uri) throws NoSuchAlgorithmException {
    String data = method + ":" + uri;
    return toHexString(encodeMD5(data));
  }

  private byte[] encodeMD5(String data) throws NoSuchAlgorithmException {
    var md = MessageDigest.getInstance("MD5");
    return md.digest(data.getBytes(StandardCharsets.UTF_8));
  }

  private String toHexString(byte[] bytes) {
    var hexString = new StringBuilder();
    for (byte b : bytes) {
      byteString.append(String.format("%02x", b));
    }
    return hexString.toString();
  }

  private String getValueFromChallenge(String challenge, String key) {
    var pattern = Matcher.compile(key + "=\"([^\"]*)\"");
    var matcher = pattern.matcher(challenge);

    if (matcher.find()) {
      return matcher.group(1);
    } else {
      throw new IllegalArgumentException(KEY_NOT_FOUND_IN_CHALLENGE_MESSAGE + key);
    }
  }
}
