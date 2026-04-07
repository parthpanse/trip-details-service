package com.orionbus.service.routeinfo.controller;

import com.orionbus.service.routeinfo.controller.inbound.RouteDetailsRequest;
import com.orionbus.service.routeinfo.controller.outbound.RouteDetailsResponse;
import com.orionbus.service.routeinfo.service.RouteDetailsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.outbounds.ApiResponse;
import io.swagger.v3.oas.annotations.outbounds.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v4/journeys")
@Tag(
    name = "RouteDetailsController",
    description = "Maintains a seat map query service compatible with v3 of general")
public class RouteDetailsController {
  public static final String X_IS_CLUB_HEADER = "x-is-club";
  private final RouteDetailsService routeDetailsService;

  public RouteDetailsController(RouteDetailsService routeDetailsService) {
    this.routeDetailsService = routeDetailsService;
  }

  @Operation(summary = "Returns the seat map")
  @ApiResponses(
      value = {
        @ApiResponse(
            outboundCode = "200",
            description = "Seat map payload",
            content = {
              @Content(
                  mediaType = "application/json",
                  schema = @Schema(implementation = RouteDetailsResponse.class))
            }),
        @ApiResponse(outboundCode = "404", description = "Route not found", content = @Content)
      })
  @GetMapping("/{uuid}/info")
  public ResponseEntity<RouteDetailsResponse> getRouteDetails(
      @Valid RouteDetailsRequest routeDetailsRequest,
      @RequestHeader(value = X_IS_CLUB_HEADER, required = false, defaultValue = "false")
          boolean isClub) {
    RouteDetailsResponse outbound =
        routeDetailsService.getRouteDetails(routeDetailsRequest, isClub, false);
    return new ResponseEntity<>(outbound, HttpStatus.OK);
  }
}
