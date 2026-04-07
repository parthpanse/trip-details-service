package com.orionbus.service.routeinfo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.loader.FixtureFactoryLoader;
import com.orionbus.service.routeinfo.client.nova.J3ServiceClient;
import com.orionbus.service.routeinfo.client.nova.provider.J3ServiceClientProvider;
import com.orionbus.service.routeinfo.client.cache.service.RouteItineraryCacheService;
import com.orionbus.service.routeinfo.controller.inbound.RouteItineraryRequest;
import com.orionbus.service.routeinfo.controller.outbound.schedule.RouteItineraryResponse;
import com.orionbus.service.routeinfo.payload.schedule.J3RouteItineraryDTO;
import com.orionbus.service.routeinfo.helpers.Base64JsonUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RouteItineraryServiceTest {

  @Mock private J3ServiceClientProvider novaServiceClientProvider;
  @Mock private RouteItineraryCacheService routeItineraryCacheService;
  @Mock private J3ServiceClient novaServiceClient;
  @Mock private RouteItineraryEventStreamService scheduleEventStreamService;

  @InjectMocks private RouteItineraryService service;

  @BeforeAll
  static void setup() {
    FixtureFactoryLoader.loadTemplates("com.orionbus.service.routeinfo.templates");
  }

  @Test
  void shouldReturnMappedResponseWhenCacheMiss() {
    var base64 =
        "W3sib3JpZ2luUmVtb3RlQ29kZSI6IjE5IiwiZGVzdGluYXRpb25SZW1vdGVDb2RlIjoiMjQiLCJzZXJ2aWNlIjoiNzU1MzciLCJncm91cCI6IkdSSkNBIiwiYm9va2luZ0VuZ2luZSI6ImJvb2tpbmdfZW5naW5lX2ozIiwidHJpcERhdGUiOiIyMDI1LTA3LTEyIiwidHJhdmVsQ29tcGFueUlkIjoiMSIsIm9yaWdpblNsdWciOiJzYW8tcGF1bG8tdGlldGUtc3AiLCJvcmlnaW5OYW1lIjoiU2FvIFBhdWxvLCBTUCAtIFRpZXRlIiwiZGVzdGluYXRpb25TbHVnIjoicmlvLWRlLWphbmVpcm8tcmoiLCJkZXN0aW5hdGlvbk5hbWUiOiJSaW8gZGUgSmFuZWlybywgUkogLSBSb2Rvdi4gZG8gUmlvIiwgImxlZyI6ICIyIn1d";
    var inbound =
        Base64JsonUtils.decode(base64, new TypeReference<List<RouteItineraryRequest>>() {});
    J3RouteItineraryDTO novaRouteItineraryDTO = Fixture.from(J3RouteItineraryDTO.class).gimme("valid");

    when(routeItineraryCacheService.getRouteItinerary(inbound.getFirst())).thenReturn(null);
    when(novaServiceClientProvider.getJ3ServiceClient(any())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteItinerary(any(), any(), any(), any(), any()))
        .thenReturn(novaRouteItineraryDTO);

    List<RouteItineraryResponse> outbound = service.getRouteItinerary(base64);

    assertNotNull(outbound);
    assertEquals(
        novaRouteItineraryDTO.getRoutes().getFirst().getTransitStops().size(),
        outbound.getFirst().getItineraryStops().size());
    assertEquals(
        novaRouteItineraryDTO.getRoutes().getFirst().getDeparture().getDate(),
        outbound.getFirst().getDeparture().getDate());
    assertEquals(
        novaRouteItineraryDTO.getRoutes().getFirst().getDeparture().getTime(),
        outbound.getFirst().getDeparture().getTime());

    verify(routeItineraryCacheService).getRouteItinerary(inbound.getFirst());
    verify(novaServiceClientProvider).getJ3ServiceClient(any());
    verify(novaServiceClient).getRouteItinerary(any(), any(), any(), any(), any());
    verify(routeItineraryCacheService).saveItineraryCache(inbound.getFirst(), novaRouteItineraryDTO);
  }

  @Test
  void shouldReturnMappedResponseWhenCacheHit() {
    var base64 =
        "W3sib3JpZ2luUmVtb3RlQ29kZSI6IjE5IiwiZGVzdGluYXRpb25SZW1vdGVDb2RlIjoiMjQiLCJzZXJ2aWNlIjoiNzU1MzciLCJncm91cCI6IkdSSkNBIiwiYm9va2luZ0VuZ2luZSI6ImJvb2tpbmdfZW5naW5lX2ozIiwidHJpcERhdGUiOiIyMDI1LTA3LTEyIiwidHJhdmVsQ29tcGFueUlkIjoiMSIsIm9yaWdpblNsdWciOiJzYW8tcGF1bG8tdGlldGUtc3AiLCJvcmlnaW5OYW1lIjoiU2FvIFBhdWxvLCBTUCAtIFRpZXRlIiwiZGVzdGluYXRpb25TbHVnIjoicmlvLWRlLWphbmVpcm8tcmoiLCJkZXN0aW5hdGlvbk5hbWUiOiJSaW8gZGUgSmFuZWlybywgUkogLSBSb2Rvdi4gZG8gUmlvIiwgImxlZyI6ICIyIn1d";
    var inbound =
        Base64JsonUtils.decode(base64, new TypeReference<List<RouteItineraryRequest>>() {});
    J3RouteItineraryDTO novaRouteItineraryDTO = Fixture.from(J3RouteItineraryDTO.class).gimme("valid");

    when(routeItineraryCacheService.getRouteItinerary(inbound.getFirst()))
        .thenReturn(novaRouteItineraryDTO);

    List<RouteItineraryResponse> outbound = service.getRouteItinerary(base64);

    assertNotNull(outbound);
    assertEquals(
        novaRouteItineraryDTO.getRoutes().getFirst().getTransitStops().size(),
        outbound.getFirst().getItineraryStops().size());
    assertEquals(
        novaRouteItineraryDTO.getRoutes().getFirst().getDeparture().getDate(),
        outbound.getFirst().getDeparture().getDate());
    assertEquals(
        novaRouteItineraryDTO.getRoutes().getFirst().getDeparture().getTime(),
        outbound.getFirst().getDeparture().getTime());

    verify(routeItineraryCacheService).getRouteItinerary(inbound.getFirst());
    verify(novaServiceClientProvider, never()).getJ3ServiceClient(any());
    verify(novaServiceClient, never()).getRouteItinerary(any(), any(), any(), any(), any());
    verify(routeItineraryCacheService, never()).saveItineraryCache(any(), any());
  }

  @Test
  void shouldReturnNullWhenJ3ServiceClientReturnsNull() {
    var base64 =
        "W3sib3JpZ2luUmVtb3RlQ29kZSI6IjE5IiwiZGVzdGluYXRpb25SZW1vdGVDb2RlIjoiMjQiLCJzZXJ2aWNlIjoiNzU1MzciLCJncm91cCI6IkdSSkNBIiwiYm9va2luZ0VuZ2luZSI6ImJvb2tpbmdfZW5naW5lX2ozIiwidHJpcERhdGUiOiIyMDI1LTA3LTEyIiwidHJhdmVsQ29tcGFueUlkIjoiMSIsIm9yaWdpblNsdWciOiJzYW8tcGF1bG8tdGlldGUtc3AiLCJvcmlnaW5OYW1lIjoiU2FvIFBhdWxvLCBTUCAtIFRpZXRlIiwiZGVzdGluYXRpb25TbHVnIjoicmlvLWRlLWphbmVpcm8tcmoiLCJkZXN0aW5hdGlvbk5hbWUiOiJSaW8gZGUgSmFuZWlybywgUkogLSBSb2Rvdi4gZG8gUmlvIiwgImxlZyI6ICIyIn1d";
    var inbound =
        Base64JsonUtils.decode(base64, new TypeReference<List<RouteItineraryRequest>>() {});

    when(routeItineraryCacheService.getRouteItinerary(inbound.getFirst())).thenReturn(null);
    when(novaServiceClientProvider.getJ3ServiceClient(any())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteItinerary(any(), any(), any(), any(), any())).thenReturn(null);

    List<RouteItineraryResponse> outbound = service.getRouteItinerary(base64);

    assertNotNull(outbound);
    assertTrue(outbound.isEmpty());
    verify(routeItineraryCacheService).getRouteItinerary(inbound.getFirst());
    verify(novaServiceClientProvider).getJ3ServiceClient(any());
    verify(novaServiceClient).getRouteItinerary(any(), any(), any(), any(), any());
    verify(routeItineraryCacheService, never()).saveItineraryCache(any(), any());
  }

  @Test
  void shouldNotSaveCacheWhenRoutesIsNull() {
    var base64 =
        "W3sib3JpZ2luUmVtb3RlQ29kZSI6IjE5IiwiZGVzdGluYXRpb25SZW1vdGVDb2RlIjoiMjQiLCJzZXJ2aWNlIjoiNzU1MzciLCJncm91cCI6IkdSSkNBIiwiYm9va2luZ0VuZ2luZSI6ImJvb2tpbmdfZW5naW5lX2ozIiwidHJpcERhdGUiOiIyMDI1LTA3LTEyIiwidHJhdmVsQ29tcGFueUlkIjoiMSIsIm9yaWdpblNsdWciOiJzYW8tcGF1bG8tdGlldGUtc3AiLCJvcmlnaW5OYW1lIjoiU2FvIFBhdWxvLCBTUCAtIFRpZXRlIiwiZGVzdGluYXRpb25TbHVnIjoicmlvLWRlLWphbmVpcm8tcmoiLCJkZXN0aW5hdGlvbk5hbWUiOiJSaW8gZGUgSmFuZWlybywgUkogLSBSb2Rvdi4gZG8gUmlvIiwgImxlZyI6ICIyIn1d";
    var inbound =
        Base64JsonUtils.decode(base64, new TypeReference<List<RouteItineraryRequest>>() {});
    J3RouteItineraryDTO novaRouteItineraryDTO = Fixture.from(J3RouteItineraryDTO.class).gimme("valid");
    novaRouteItineraryDTO.setRoutes(null);

    when(routeItineraryCacheService.getRouteItinerary(inbound.getFirst())).thenReturn(null);
    when(novaServiceClientProvider.getJ3ServiceClient(any())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteItinerary(any(), any(), any(), any(), any()))
        .thenReturn(novaRouteItineraryDTO);

    List<RouteItineraryResponse> outbound = service.getRouteItinerary(base64);

    assertNotNull(outbound);
    assertNull(outbound.getFirst().getItineraryStops());
    verify(routeItineraryCacheService, never()).saveItineraryCache(any(), any());
  }

  @Test
  void shouldNotSaveCacheWhenRoutesIsEmpty() {
    var base64 =
        "W3sib3JpZ2luUmVtb3RlQ29kZSI6IjE5IiwiZGVzdGluYXRpb25SZW1vdGVDb2RlIjoiMjQiLCJzZXJ2aWNlIjoiNzU1MzciLCJncm91cCI6IkdSSkNBIiwiYm9va2luZ0VuZ2luZSI6ImJvb2tpbmdfZW5naW5lX2ozIiwidHJpcERhdGUiOiIyMDI1LTA3LTEyIiwidHJhdmVsQ29tcGFueUlkIjoiMSIsIm9yaWdpblNsdWciOiJzYW8tcGF1bG8tdGlldGUtc3AiLCJvcmlnaW5OYW1lIjoiU2FvIFBhdWxvLCBTUCAtIFRpZXRlIiwiZGVzdGluYXRpb25TbHVnIjoicmlvLWRlLWphbmVpcm8tcmoiLCJkZXN0aW5hdGlvbk5hbWUiOiJSaW8gZGUgSmFuZWlybywgUkogLSBSb2Rvdi4gZG8gUmlvIiwgImxlZyI6ICIyIn1d";
    var inbound =
        Base64JsonUtils.decode(base64, new TypeReference<List<RouteItineraryRequest>>() {});
    J3RouteItineraryDTO novaRouteItineraryDTO = Fixture.from(J3RouteItineraryDTO.class).gimme("valid");
    novaRouteItineraryDTO.setRoutes(Collections.emptyList());

    when(routeItineraryCacheService.getRouteItinerary(inbound.getFirst())).thenReturn(null);
    when(novaServiceClientProvider.getJ3ServiceClient(any())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteItinerary(any(), any(), any(), any(), any()))
        .thenReturn(novaRouteItineraryDTO);

    List<RouteItineraryResponse> outbound = service.getRouteItinerary(base64);

    assertNotNull(outbound);
    assertNull(outbound.getFirst().getItineraryStops());
    verify(routeItineraryCacheService, never()).saveItineraryCache(any(), any());
  }

  @Test
  void shouldNotSaveCacheWhenTransitStopsIsNull() {
    var base64 =
        "W3sib3JpZ2luUmVtb3RlQ29kZSI6IjE5IiwiZGVzdGluYXRpb25SZW1vdGVDb2RlIjoiMjQiLCJzZXJ2aWNlIjoiNzU1MzciLCJncm91cCI6IkdSSkNBIiwiYm9va2luZ0VuZ2luZSI6ImJvb2tpbmdfZW5naW5lX2ozIiwidHJpcERhdGUiOiIyMDI1LTA3LTEyIiwidHJhdmVsQ29tcGFueUlkIjoiMSIsIm9yaWdpblNsdWciOiJzYW8tcGF1bG8tdGlldGUtc3AiLCJvcmlnaW5OYW1lIjoiU2FvIFBhdWxvLCBTUCAtIFRpZXRlIiwiZGVzdGluYXRpb25TbHVnIjoicmlvLWRlLWphbmVpcm8tcmoiLCJkZXN0aW5hdGlvbk5hbWUiOiJSaW8gZGUgSmFuZWlybywgUkogLSBSb2Rvdi4gZG8gUmlvIiwgImxlZyI6ICIyIn1d";
    var inbound =
        Base64JsonUtils.decode(base64, new TypeReference<List<RouteItineraryRequest>>() {});
    J3RouteItineraryDTO novaRouteItineraryDTO = Fixture.from(J3RouteItineraryDTO.class).gimme("valid");
    novaRouteItineraryDTO.getRoutes().getFirst().setTransitStops(null);

    when(routeItineraryCacheService.getRouteItinerary(inbound.getFirst())).thenReturn(null);
    when(novaServiceClientProvider.getJ3ServiceClient(any())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteItinerary(any(), any(), any(), any(), any()))
        .thenReturn(novaRouteItineraryDTO);

    List<RouteItineraryResponse> outbound = service.getRouteItinerary(base64);

    assertNotNull(outbound);
    assertNull(outbound.getFirst().getItineraryStops());
    verify(routeItineraryCacheService, never()).saveItineraryCache(any(), any());
  }

  @Test
  void shouldNotSaveCacheWhenTransitStopsIsEmpty() {
    var base64 =
        "W3sib3JpZ2luUmVtb3RlQ29kZSI6IjE5IiwiZGVzdGluYXRpb25SZW1vdGVDb2RlIjoiMjQiLCJzZXJ2aWNlIjoiNzU1MzciLCJncm91cCI6IkdSSkNBIiwiYm9va2luZ0VuZ2luZSI6ImJvb2tpbmdfZW5naW5lX2ozIiwidHJpcERhdGUiOiIyMDI1LTA3LTEyIiwidHJhdmVsQ29tcGFueUlkIjoiMSIsIm9yaWdpblNsdWciOiJzYW8tcGF1bG8tdGlldGUtc3AiLCJvcmlnaW5OYW1lIjoiU2FvIFBhdWxvLCBTUCAtIFRpZXRlIiwiZGVzdGluYXRpb25TbHVnIjoicmlvLWRlLWphbmVpcm8tcmoiLCJkZXN0aW5hdGlvbk5hbWUiOiJSaW8gZGUgSmFuZWlybywgUkogLSBSb2Rvdi4gZG8gUmlvIiwgImxlZyI6ICIyIn1d";
    var inbound =
        Base64JsonUtils.decode(base64, new TypeReference<List<RouteItineraryRequest>>() {});
    J3RouteItineraryDTO novaRouteItineraryDTO = Fixture.from(J3RouteItineraryDTO.class).gimme("valid");
    novaRouteItineraryDTO.getRoutes().getFirst().setTransitStops(Collections.emptyList());

    when(routeItineraryCacheService.getRouteItinerary(inbound.getFirst())).thenReturn(null);
    when(novaServiceClientProvider.getJ3ServiceClient(any())).thenReturn(novaServiceClient);
    when(novaServiceClient.getRouteItinerary(any(), any(), any(), any(), any()))
        .thenReturn(novaRouteItineraryDTO);

    List<RouteItineraryResponse> outbound = service.getRouteItinerary(base64);

    assertNotNull(outbound);
    assertNull(outbound.getFirst().getItineraryStops());
    verify(routeItineraryCacheService, never()).saveItineraryCache(any(), any());
  }
}
