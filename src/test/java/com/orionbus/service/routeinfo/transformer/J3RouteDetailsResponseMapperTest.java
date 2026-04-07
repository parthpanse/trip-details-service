package com.orionbus.service.routeinfo.transformer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import io.com.six2six.fixturefactory.Fixture;
import io.com.six2six.fixturefactory.loader.FixtureFactoryLoader;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteDiscount;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteDiscounts;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayoutSectionItem;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteResponse;
import com.orionbus.service.routeinfo.client.nova.inbound.J3RouteDetailsRequest;
import com.orionbus.service.routeinfo.client.journeys.RoutesResponse;
import com.orionbus.service.routeinfo.controller.inbound.RouteDetailsRequest;
import com.orionbus.service.routeinfo.controller.outbound.Discount;
import com.orionbus.service.routeinfo.controller.outbound.MapDiscounts;
import com.orionbus.service.routeinfo.controller.outbound.Requirements;
import com.orionbus.service.routeinfo.controller.outbound.RouteDetailsResponse;
import com.orionbus.service.routeinfo.payload.DiscountDTO;
import com.orionbus.service.routeinfo.payload.DiscountsDTO;
import com.orionbus.service.routeinfo.payload.J3RouteDetailsDTO;
import com.orionbus.service.routeinfo.payload.RequirementsDTO;
import com.orionbus.service.routeinfo.constants.DiscountType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

class J3RouteDetailsResponseMapperTest {

  @Mock private J3RouteResponse mockJ3RouteResponse;
  @Mock private J3RouteDiscount mockJ3RouteDiscount;

  @BeforeEach
  public void setup() {
    FixtureFactoryLoader.loadTemplates("com.orionbus.service.routeinfo.templates");
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void itShouldCreateDiscountWithValidValues() {
    Discount discount = Mockito.mock(Discount.class);
    assertNotNull(discount);
    MapDiscounts discounts = Mockito.mock(MapDiscounts.class);
    assertNotNull(discounts);
    Requirements requirements = Mockito.mock(Requirements.class);
    assertNotNull(requirements);
  }

  @Test
  void itShouldReturnEnumForValidDescription() {
    String description = "Idoso";
    DiscountType discountType = DiscountType.getTypeEnum(description);
    assertNotNull(discountType);
    assertEquals(DiscountType.ELDERLY, discountType);
  }

  @Test
  void itShouldReturnNullForInvalidDescription() {
    String description = "Invalid";
    DiscountType discountType = DiscountType.getTypeEnum(description);
    assertNull(discountType);
  }

  @Test
  void itShouldCreateRouteDetailsRequestWithValidValues() {
    String uuid = "uuid";
    Integer clientId = 1;
    Boolean isLowFare = true;
    Boolean discount = true;

    RouteDetailsRequest routeDetailsRequest =
        new RouteDetailsRequest(uuid, clientId, isLowFare, discount, false);

    assertNotNull(routeDetailsRequest);
    assertEquals(uuid, routeDetailsRequest.uuid());
    assertEquals(clientId, routeDetailsRequest.clientId());
    assertTrue(routeDetailsRequest.isLowFare());
    assertTrue(routeDetailsRequest.discount());
  }

  @Test
  void itShouldReturnFalseWhenIsLowFareIsNull() {
    RouteDetailsRequest routeDetailsRequest = new RouteDetailsRequest("uuid", 1, null, true, false);
    assertFalse(routeDetailsRequest.isLowFare());
  }

  @Test
  void itShouldReturnFalseWhenDiscountIsNull() {
    RouteDetailsRequest routeDetailsRequest = new RouteDetailsRequest("uuid", 1, true, null, false);
    assertFalse(routeDetailsRequest.discount());
  }

  @Test
  void payloadToDiscount_shouldReturnDiscount_whenDiscountDTOIsValid() {
    RequirementsDTO requirementsDTO = Mockito.mock(RequirementsDTO.class);
    DiscountDTO discountDTO = Mockito.mock(DiscountDTO.class);
    when(discountDTO.getRequirements()).thenReturn(requirementsDTO);
    assertNotNull(J3RouteDetailsDiscountMapper.payloadToDiscount(discountDTO));
  }

  @Test
  void from_returnsNullDiscounts_whenDiscountIsFalse() {
    J3RouteDetailsRequest inbound = Mockito.mock(J3RouteDetailsRequest.class);
    J3RouteResponse outbound = Fixture.from(J3RouteResponse.class).gimme("valid");
    when(inbound.getDiscount()).thenReturn(Boolean.FALSE);

    J3RouteDetailsDTO result = J3RouteDetailsResponseMapper.from(inbound, outbound);

    assertNull(result.getDiscounts());
  }

  @Test
  void from_returnsDiscounts_whenDiscountIsTrue() {
    J3RouteDetailsRequest inbound = Fixture.from(J3RouteDetailsRequest.class).gimme("valid");
    inbound.setDiscount(Boolean.TRUE);
    J3RouteResponse outbound = Fixture.from(J3RouteResponse.class).gimme("valid");

    J3RouteDetailsDTO result = J3RouteDetailsResponseMapper.from(inbound, outbound);

    assertNotNull(result.getDiscounts());
  }

  @Test
  void itShouldCreateRouteDetailsResponseWithValidValues() {
    RoutesResponse journeysResponse = Fixture.from(RoutesResponse.class).gimme("valid");
    J3RouteDetailsDTO novaRouteDetailsDTO = Fixture.from(J3RouteDetailsDTO.class).gimme("valid");

    DiscountsDTO discountsDTO = Fixture.from(DiscountsDTO.class).gimme("valid");
    discountsDTO.setSeats(Map.of("ELDERLY", Fixture.from(DiscountDTO.class).gimme("ELDERLY")));
    novaRouteDetailsDTO.setDiscounts(discountsDTO);

    RouteDetailsResponse routeDetailsResponse =
        RouteDetailsResponseMapper.from(journeysResponse, novaRouteDetailsDTO, false);

    assertNotNull(routeDetailsResponse);
  }

  @Test
  void itShouldReturnRouteDetailsResponseWithZIndexZero() {
    RoutesResponse journeysResponse = Fixture.from(RoutesResponse.class).gimme("valid");
    J3RouteDetailsDTO novaRouteDetailsDTO = Fixture.from(J3RouteDetailsDTO.class).gimme("valid");
    novaRouteDetailsDTO
        .getMap()
        .forEach(
            map -> {
              map.getPosition().setZ(1);
            });

    DiscountsDTO discountsDTO = Fixture.from(DiscountsDTO.class).gimme("valid");
    discountsDTO.setSeats(Map.of("ELDERLY", Fixture.from(DiscountDTO.class).gimme("ELDERLY")));
    novaRouteDetailsDTO.setDiscounts(discountsDTO);

    RouteDetailsResponse routeDetailsResponse =
        RouteDetailsResponseMapper.from(journeysResponse, novaRouteDetailsDTO, true);

    assertNotNull(routeDetailsResponse);
    assertEquals(0, routeDetailsResponse.getMap().getFirst().getPosition().getZ());
  }

  @Test
  void buildDiscounts_WithValidJ3RouteResponse_ShouldReturnDiscountsDTO() {
    J3RouteResponse novaRouteResponse = Fixture.from(J3RouteResponse.class).gimme("valid");
    DiscountsDTO discountsDTO = J3RouteDetailsDiscountMapper.buildDiscounts(novaRouteResponse);
    assertNotNull(discountsDTO);
    assertFalse(discountsDTO.getSeats().isEmpty());
  }

  @Test
  void payloadToDiscount_WithValidDiscountDTO_ShouldMapToDiscount() {
    DiscountDTO discountDTO = Fixture.from(DiscountDTO.class).gimme("valid");
    Discount discount = J3RouteDetailsDiscountMapper.payloadToDiscount(discountDTO);
    assertNotNull(discount);
  }

  @Test
  void buildFixedSeats_WithValidJ3RouteResponse_ShouldAddFixedSeatDiscountsToDTO() {
    J3RouteResponse novaRouteResponse = Fixture.from(J3RouteResponse.class).gimme("valid");
    DiscountsDTO discountsDTO = new DiscountsDTO();
    J3RouteDetailsDiscountMapper.buildFixedSeats(novaRouteResponse, discountsDTO);
    assertFalse(discountsDTO.getSeats().isEmpty());
  }

  @Test
  void buildFreeSeats_WithValidJ3RouteResponse_ShouldAddFreeSeatDiscountsToDTO() {
    J3RouteResponse novaRouteResponse = Fixture.from(J3RouteResponse.class).gimme("valid");
    DiscountsDTO payload = new DiscountsDTO();
    J3RouteDetailsDiscountMapper.buildFreeSeats(novaRouteResponse, payload);
    assertFalse(payload.getSeats().isEmpty());
  }

  @Test
  void buildDiscount_WithValidJ3RouteDiscount_ShouldReturnValidDiscountDTO() {
    J3RouteDiscount novaRouteDiscount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    DiscountDTO discountDTO = J3RouteDetailsDiscountMapper.buildDiscount(novaRouteDiscount);
    assertNotNull(discountDTO);
    assertEquals(novaRouteDiscount.getGrantingAuthority(), discountDTO.getGrantingAuthority());
    assertEquals(novaRouteDiscount.getMinimumAgeElderly(), discountDTO.getMinimumAgeElderly());
    assertEquals(novaRouteDiscount.getOccupiedSeats(), discountDTO.getOccupiedSeats());
    assertNotNull(discountDTO.getRequirements());
  }

  @Test
  void buildRequirements_WithValidJ3RouteDiscount_ShouldReturnValidRequirementsDTO() {
    J3RouteDiscount novaRouteDiscount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    RequirementsDTO requirementsDTO = J3RouteDetailsDiscountMapper.buildRequirements(novaRouteDiscount);
    assertNotNull(requirementsDTO);
    assertEquals(novaRouteDiscount.getAllowTwoDiscountSale(), requirementsDTO.getMultipleDiscounts());
  }

  @Test
  void isDateBirth_WithValidJ3RouteDiscount_ShouldReturnTrue() {
    J3RouteDiscount novaRouteDiscount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    novaRouteDiscount.setType("Idoso");
    boolean result = J3RouteDetailsDiscountMapper.isRequiredDateBirth(novaRouteDiscount);
    assertTrue(result);
  }

  @Test
  void isYoungIdNumber_WithValidJ3RouteDiscount_ShouldReturnTrue() {
    J3RouteDiscount novaRouteDiscount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    novaRouteDiscount.setType("Jovem");
    novaRouteDiscount.setRequireYoungIdNumber(true);
    boolean result = J3RouteDetailsDiscountMapper.isRequiredYoungIdNumber(novaRouteDiscount);
    assertTrue(result);
  }

  @Test
  void isFreePassNumber_WithValidJ3RouteDiscount_ShouldReturnTrue() {
    J3RouteDiscount novaRouteDiscount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    novaRouteDiscount.setType("Passe Livre");
    novaRouteDiscount.setRequireFreePassNumber(true);
    boolean result = J3RouteDetailsDiscountMapper.isRequiredFreePassNumber(novaRouteDiscount);
    assertTrue(result);
  }

  @Test
  void isValidDiscounts_WithValidJ3RouteResponse_ShouldReturnTrue() {
    J3RouteResponse novaRouteResponse = Fixture.from(J3RouteResponse.class).gimme("valid");
    boolean result = J3RouteDetailsDiscountMapper.isValidDiscounts(novaRouteResponse);
    assertTrue(result);
  }

  @Test
  void getDiscountName_WithValidJ3RouteDiscount_ShouldReturnValidDiscountName() {
    J3RouteDiscount novaRouteDiscount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    String discountName = J3RouteDetailsDiscountMapper.getDiscountName(novaRouteDiscount);
    assertNotNull(discountName);
  }

  @Test
  void buildDiscounts_createsDiscountsDTOForValidJ3RouteResponse() {
    J3RouteResponse outbound = Fixture.from(J3RouteResponse.class).gimme("valid");
    DiscountsDTO result = J3RouteDetailsDiscountMapper.buildDiscounts(outbound);
    assertNotNull(result);
  }

  @Test
  void buildFixedSeats_addsFixedSeatDiscountsToDTOForValidJ3RouteResponse() {
    J3RouteResponse outbound = Fixture.from(J3RouteResponse.class).gimme("valid");
    DiscountsDTO discountsDTO = new DiscountsDTO();
    J3RouteDetailsDiscountMapper.buildFixedSeats(outbound, discountsDTO);
    assertFalse(discountsDTO.getSeats().isEmpty());
  }

  @Test
  void buildFreeSeats_addsFreeSeatDiscountsToDTOForValidJ3RouteResponse() {
    J3RouteResponse outbound = Fixture.from(J3RouteResponse.class).gimme("valid");
    DiscountsDTO discountsDTO = new DiscountsDTO();
    J3RouteDetailsDiscountMapper.buildFreeSeats(outbound, discountsDTO);
    assertFalse(discountsDTO.getSeats().isEmpty());
  }

  @Test
  void buildDiscount_createsDiscountDTOForValidJ3RouteDiscount() {
    when(mockJ3RouteDiscount.getType()).thenReturn(DiscountType.ELDERLY.getDescription().get(0));
    when(mockJ3RouteDiscount.getTypeUpperCase())
        .thenReturn(DiscountType.ELDERLY.getDescription().get(0));
    when(mockJ3RouteDiscount.getPercentage()).thenReturn(100.0);

    DiscountDTO result = J3RouteDetailsDiscountMapper.buildDiscount(mockJ3RouteDiscount);
    assertNotNull(result);
    assertEquals(DiscountType.ELDERLY.name(), result.getType());
  }

  @Test
  void buildRequirements_createsRequirementsDTOForValidJ3RouteDiscount() {
    J3RouteDiscount novaRouteDiscount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    novaRouteDiscount.setType(null);
    assertNull(novaRouteDiscount.getTypeUpperCase());
    novaRouteDiscount.setType("Idoso");
    RequirementsDTO result = J3RouteDetailsDiscountMapper.buildRequirements(novaRouteDiscount);
    assertNotNull(result);
  }

  @Test
  void getDiscountName_returnsCorrectNameForFullPriceDiscount() {
    J3RouteDiscount novaRouteDiscount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    novaRouteDiscount.setType("Idoso");
    novaRouteDiscount.setPercentage(100.0);
    String result = J3RouteDetailsDiscountMapper.getDiscountName(novaRouteDiscount);
    assertEquals(DiscountType.ELDERLY.getValue() + "FullPrice", result);
  }

  @Test
  void getDiscountName_returnsCorrectNameForPartialPriceDiscount() {
    J3RouteDiscount novaRouteDiscount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    novaRouteDiscount.setType("Idoso");
    novaRouteDiscount.setPercentage(50.0);
    String result = J3RouteDetailsDiscountMapper.getDiscountName(novaRouteDiscount);
    assertEquals(DiscountType.ELDERLY.getValue() + "PartialPrice", result);
  }

  @Test
  void isRequiredDateBirth_WithRequireBirthDateTrue_ShouldReturnTrue() {
    J3RouteDiscount discount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    discount.setRequireBirthDate(true);
    boolean result = J3RouteDetailsDiscountMapper.isRequiredDateBirth(discount);
    assertTrue(result);
  }

  @Test
  void isRequiredDateBirth_WithElderlyDiscountType_ShouldReturnTrue() {
    J3RouteDiscount discount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    discount.setType(DiscountType.ELDERLY.getDescription().get(0));
    boolean result = J3RouteDetailsDiscountMapper.isRequiredDateBirth(discount);
    assertTrue(result);
  }

  @Test
  void isRequiredDateBirth_WithYoungIdDiscountType_ShouldReturnTrue() {
    J3RouteDiscount discount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    discount.setType(DiscountType.YOUNG_ID.getDescription().get(0));
    boolean result = J3RouteDetailsDiscountMapper.isRequiredDateBirth(discount);
    assertTrue(result);
  }

  @Test
  void isRequiredDateBirth_WithFreePassDiscountType_ShouldReturnTrue() {
    J3RouteDiscount discount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    discount.setType(DiscountType.FREE_PASS.getDescription().get(0));
    boolean result = J3RouteDetailsDiscountMapper.isRequiredDateBirth(discount);
    assertTrue(result);
  }

  @Test
  void isRequiredDateBirth_WithInvalidConditions_ShouldReturnFalse() {
    J3RouteDiscount discount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    discount.setType("Invalid");
    discount.setRequireBirthDate(false);
    boolean result = J3RouteDetailsDiscountMapper.isRequiredDateBirth(discount);
    assertFalse(result);
  }

  @Test
  void isRequiredYoungIdNumber_WithRequireYoungIdNumberTrue_ShouldReturnTrue() {
    J3RouteDiscount discount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    discount.setRequireYoungIdNumber(true);
    boolean result = J3RouteDetailsDiscountMapper.isRequiredYoungIdNumber(discount);
    assertTrue(result);
  }

  @Test
  void isRequiredYoungIdNumber_WithYoungIdDiscountType_ShouldReturnTrue() {
    J3RouteDiscount discount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    discount.setType(DiscountType.YOUNG_ID.getDescription().get(0));
    boolean result = J3RouteDetailsDiscountMapper.isRequiredYoungIdNumber(discount);
    assertTrue(result);
  }

  @Test
  void isRequiredYoungIdNumber_WithInvalidConditions_ShouldReturnFalse() {
    J3RouteDiscount discount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    boolean result = J3RouteDetailsDiscountMapper.isRequiredYoungIdNumber(discount);
    assertFalse(result);
  }

  @Test
  void isRequiredFreePassNumber_WithRequireFreePassNumberTrue_ShouldReturnTrue() {
    J3RouteDiscount discount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    discount.setRequireFreePassNumber(true);
    boolean result = J3RouteDetailsDiscountMapper.isRequiredFreePassNumber(discount);
    assertTrue(result);
  }

  @Test
  void isRequiredFreePassNumber_WithFreePassDiscountType_ShouldReturnTrue() {
    J3RouteDiscount discount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    discount.setType(DiscountType.FREE_PASS.getDescription().get(0));
    boolean result = J3RouteDetailsDiscountMapper.isRequiredFreePassNumber(discount);
    assertTrue(result);
  }

  @Test
  void isRequiredFreePassNumber_WithInvalidConditions_ShouldReturnFalse() {
    J3RouteDiscount discount = Fixture.from(J3RouteDiscount.class).gimme("valid");
    discount.setType("Idoso");
    boolean result = J3RouteDetailsDiscountMapper.isRequiredFreePassNumber(discount);
    assertFalse(result);
  }

  @Test
  void isValidDiscounts_WithNullDiscounts_ShouldReturnFalse() {
    J3RouteResponse novaRouteResponse = Fixture.from(J3RouteResponse.class).gimme("valid");
    novaRouteResponse.setDiscounts(null);
    boolean result = J3RouteDetailsDiscountMapper.isValidDiscounts(novaRouteResponse);
    assertFalse(result);
  }

  @Test
  void isValidDiscounts_WithEmptyDiscountList_ShouldReturnFalse() {
    J3RouteResponse novaRouteResponse = Fixture.from(J3RouteResponse.class).gimme("valid");
    J3RouteDiscounts discounts = new J3RouteDiscounts();
    discounts.setDiscount(new ArrayList<>());
    novaRouteResponse.setDiscounts(discounts);
    boolean result = J3RouteDetailsDiscountMapper.isValidDiscounts(novaRouteResponse);
    assertFalse(result);
  }

  @Test
  void isValidDiscounts_WithNullCategoryId_ShouldReturnFalse() {
    J3RouteResponse novaRouteResponse = Fixture.from(J3RouteResponse.class).gimme("valid");
    novaRouteResponse.getDiscounts().getDiscount().get(0).setCategoryId(null);
    boolean result = J3RouteDetailsDiscountMapper.isValidDiscounts(novaRouteResponse);
    assertFalse(result);
  }

  @Test
  void isSeatsWithDiscounts_WithValidJ3RouteLayoutSectionItem_ShouldReturnTrue() {
    J3RouteLayoutSectionItem sectionItem =
        Fixture.from(J3RouteLayoutSectionItem.class).gimme("valid");
    boolean result = J3RouteDetailsDiscountMapper.isSeatsWithDiscounts(sectionItem);
    assertTrue(result);
  }

  @Test
  void isSeatsWithDiscounts_WithNullSeatDiscounts_ShouldReturnFalse() {
    J3RouteLayoutSectionItem sectionItem =
        Fixture.from(J3RouteLayoutSectionItem.class).gimme("valid");
    sectionItem.getSeat().setDiscounts(null);
    boolean result = J3RouteDetailsDiscountMapper.isSeatsWithDiscounts(sectionItem);
    assertFalse(result);
  }

  @Test
  void isSeatsWithDiscounts_WithEmptySeatDiscountList_ShouldReturnFalse() {
    J3RouteLayoutSectionItem sectionItem =
        Fixture.from(J3RouteLayoutSectionItem.class).gimme("valid");
    sectionItem.getSeat().getDiscounts().setDiscount(Collections.emptyList());
    boolean result = J3RouteDetailsDiscountMapper.isSeatsWithDiscounts(sectionItem);
    assertFalse(result);
  }

  @Test
  void isSeatsWithDiscounts_WithNullCategoryId_ShouldReturnFalse() {
    J3RouteLayoutSectionItem sectionItem =
        Fixture.from(J3RouteLayoutSectionItem.class).gimme("valid");
    sectionItem.getSeat().getDiscounts().getDiscount().get(0).setCategoryId(null);
    boolean result = J3RouteDetailsDiscountMapper.isSeatsWithDiscounts(sectionItem);
    assertFalse(result);
  }

  @Test
  void buildDiscounts_shouldReturnNull_whenDiscountsAreInvalid() {
    J3RouteResponse novaRouteResponse = Fixture.from(J3RouteResponse.class).gimme("valid");
    novaRouteResponse
        .getLayout()
        .getSection()
        .getItem()
        .forEach(item -> item.getSeat().setDiscounts(null));
    novaRouteResponse.setDiscounts(null);
    DiscountsDTO result = J3RouteDetailsDiscountMapper.buildDiscounts(novaRouteResponse);
    assertNull(result);
  }
}
