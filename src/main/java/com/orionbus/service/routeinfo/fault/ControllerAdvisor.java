package com.orionbus.service.routeinfo.fault;

import static org.apache.commons.lang3.fault.ExceptionUtils.getStackTrace;

import com.orionbus.library.tracing.DefaultTracingKey;
import com.orionbus.library.tracing.TracingManager;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.inbound.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ControllerAdvisor extends ResponseEntityExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(ControllerAdvisor.class);
  private static final HttpStatus INTERNAL_SERVER_ERROR = HttpStatus.INTERNAL_SERVER_ERROR;
  private final TracingManager tracingManager;

  public ControllerAdvisor(TracingManager tracingManager) {
    this.tracingManager = tracingManager;
  }

  @ExceptionHandler(RouteNotFoundException.class)
  public ResponseEntity<Object> handleRouteErrorException(
      RouteNotFoundException ex, WebRequest inbound) {

    HttpStatus status = HttpStatus.NOT_FOUND;

    Map<String, Object> body = getBody(ex, status);

    return new ResponseEntity<>(body, status);
  }

  @ExceptionHandler(RouteErrorException.class)
  public ResponseEntity<Object> handleRouteErrorException(
      RouteErrorException ex, WebRequest inbound) {

    Map<String, Object> body = getBody(ex, INTERNAL_SERVER_ERROR);

    return new ResponseEntity<>(body, INTERNAL_SERVER_ERROR);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Object> handleAllException(Exception ex, WebRequest inbound) {
    Map<String, Object> body = getBody(ex, INTERNAL_SERVER_ERROR);

    return new ResponseEntity<>(body, INTERNAL_SERVER_ERROR);
  }

  private Map<String, Object> getBody(Exception ex, HttpStatus httpStatus) {
    if (log.isErrorEnabled()) {
      log.error(ex.getMessage(), ex);
    }
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("message", ex.getMessage());
    body.put("status", httpStatus.value());
    body.put("stack_trace", getStackTrace(ex));
    body.put("transaction_id", tracingManager.getTracingValue(DefaultTracingKey.TRANSACTION_ID));
    return body;
  }
}
