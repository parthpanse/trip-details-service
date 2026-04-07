package com.orionbus.service.routeinfo.controller.inbound;

public record RouteItineraryRequest(
    String originRemoteCode,
    String destinationRemoteCode,
    String service,
    String routeDate,
    String group,
    String bookingEngine,
    String travelCompanyId,
    String originSlug,
    String originName,
    String destinationSlug,
    String destinationName,
    String leg) {}
