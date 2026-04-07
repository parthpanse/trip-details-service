package com.orionbus.service.routeinfo.config;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.NoSuchAlgorithmException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChallengeResponseParserTest {

  public static final String CHALLENGE = "realm=\"1\" nonce=\"1\" qop=\"auth\"";
  public static final String WRONG_CHALLENGE = "realm=1 nonce=\"1\" qop=\"auth\"";
  public static final String EMPTY_QUERY = "";
  private static ChallengeResponseParser challengeResponseParser;

  @BeforeAll
  static void BeforeAll() {
    challengeResponseParser = new ChallengeResponseParser("rocket", "rocket");
  }

  @Test
  void itShouldReturnDigestString() throws NoSuchAlgorithmException {
    var digest = challengeResponseParser.parseChallenge(CHALLENGE, EMPTY_QUERY);
    Assertions.assertNotNull(digest);
  }

  @Test
  void itShouldThrowAnExceptionWhenChallengeKeyNotFound() {
    assertThrows(
        IllegalArgumentException.class,
        () -> challengeResponseParser.parseChallenge(WRONG_CHALLENGE, EMPTY_QUERY));
  }
}
