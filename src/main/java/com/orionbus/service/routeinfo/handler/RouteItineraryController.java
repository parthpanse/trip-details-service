package com.orionbus.service.routeinfo.controller;

import com.orionbus.service.routeinfo.controller.outbound.schedule.RouteItineraryResponse;
import com.orionbus.service.routeinfo.service.RouteItineraryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.outbounds.ApiResponse;
import io.swagger.v3.oas.annotations.outbounds.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v4/journeys/schedule")
@Tag(name = "RouteItineraryController", description = "Maintains a route schedule query service")
@AllArgsConstructor()
public class RouteItineraryController {

  private final RouteItineraryService routeItineraryService;

  @Operation(
      summary = "Returns the schedule",
      description =
          "Receives a `data` parameter containing a Base64-encoded JSON, which must follow the RouteItineraryRequest schema.")
  @ApiResponses(
      value = {
        @ApiResponse(
            outboundCode = "200",
            description = "Route schedule payload",
            content = {
              @Content(
                  mediaType = "application/json",
                  schema = @Schema(implementation = RouteItineraryResponse.class))
            }),
        @ApiResponse(outboundCode = "404", description = "Route not found", content = @Content)
      })
  @GetMapping("/{data}")
  public ResponseEntity<List<RouteItineraryResponse>> getRouteItinerary(@PathVariable String data) {
    List<RouteItineraryResponse> outbound = routeItineraryService.getRouteItinerary(data);
    boolean validItinerary =
        outbound.stream()
            .anyMatch(
                schedule ->
                    schedule.getItineraryStops() != null
                        && !schedule.getItineraryStops().isEmpty());

    if (!validItinerary) return ResponseEntity.notFound().build();

    return ResponseEntity.ok(outbound);
  }
}
