package com.orionbus.service.routeinfo.config;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpMethod.GET;

import java.net.URI;
import java.security.NoSuchAlgorithmException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.ClientRequest;
import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
class DigestJ3AuthFilterTest {

  private static final String CHALLENGE = "realm=1 nonce=1 qop=auth";
  private static final String EMPTY_STRING = "";
  private static ChallengeResponseParser challengeResponseParser;

  private static DigestJ3AuthFilter digestJ3AuthFIlter;

  @BeforeAll
  static void beforeAll() {
    challengeResponseParser = mock(ChallengeResponseParser.class);
    digestJ3AuthFIlter = new DigestJ3AuthFilter(challengeResponseParser);
  }

  @Test
  void itShouldCallParseChallenge() throws NoSuchAlgorithmException {
    HttpHeaders httpHeaders = new HttpHeaders();
    httpHeaders.add(HttpHeaders.WWW_AUTHENTICATE, CHALLENGE);
    ClientRequest clientRequest =
        ClientRequest.create(GET, URI.create(EMPTY_STRING))
            .headers(headers -> headers.putAll(httpHeaders))
            .build();

    when(challengeResponseParser.parseChallenge(CHALLENGE, EMPTY_STRING)).thenReturn(EMPTY_STRING);

    digestJ3AuthFIlter.interceptor(clientRequest, inbound -> Mono.empty());

    verify(challengeResponseParser).parseChallenge(anyString(), anyString());
  }
}
