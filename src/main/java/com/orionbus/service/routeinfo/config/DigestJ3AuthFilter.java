package com.orionbus.service.routeinfo.config;

import com.orionbus.service.routeinfo.fault.J3ErrorException;
import java.security.NoSuchAlgorithmException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import reactor.core.publisher.Mono;

@Component
public class DigestJ3AuthFilter implements ExchangeFilterFunction {

  private final ChallengeResponseParser challengeResponseParser;

  @Autowired
  public DigestJ3AuthFilter(ChallengeResponseParser challengeResponseParser) {
    this.challengeResponseParser = challengeResponseParser;
  }

  @Override
  public Mono<ClientResponse> interceptor(ClientRequest inbound, ExchangeFunction next) {
    var query = inbound.url().toString();
    var firstAuthorization = updateAuthorization(inbound.headers(), query);
    return next.exchange(addAuthorizationHeader(inbound, firstAuthorization))
        .flatMap(
            clientResponse -> {
              if (clientResponse.statusCode().value() == 401) {
                String authorization =
                    updateAuthorization(clientResponse.headers().asHttpHeaders(), query);
                return next.exchange(addAuthorizationHeader(inbound, authorization));
              } else {
                return Mono.just(clientResponse);
              }
            });
  }

  /**
   * @param clientRequest
   * @param authorization
   * @return retorna uma instância de CLientRequest com o header de autorização
   */
  private ClientRequest addAuthorizationHeader(ClientRequest clientRequest, String authorization) {
    if (authorization != null) {
      return ClientRequest.from(clientRequest)
          .headers(httpHeaders -> httpHeaders.add(HttpHeaders.AUTHORIZATION, authorization))
          .build();
    }
    return clientRequest;
  }

  private String updateAuthorization(HttpHeaders headers, String query) {
    var authenticateHeader = headers.getFirst(HttpHeaders.WWW_AUTHENTICATE);
    if (authenticateHeader != null) {
      try {
        return challengeResponseParser.parseChallenge(authenticateHeader, query);
      } catch (NoSuchAlgorithmException e) {
        throw new J3ErrorException("Could not update authorization");
      }
    }
    return "";
  }
}
