package com.orionbus.service.routeinfo.transformer;

import com.orionbus.service.routeinfo.client.nova.verify.J3RouteDiscount;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteLayoutSectionItem;
import com.orionbus.service.routeinfo.client.nova.verify.J3RouteResponse;
import com.orionbus.service.routeinfo.controller.outbound.Discount;
import com.orionbus.service.routeinfo.controller.outbound.Requirements;
import com.orionbus.service.routeinfo.payload.DiscountDTO;
import com.orionbus.service.routeinfo.payload.DiscountsDTO;
import com.orionbus.service.routeinfo.payload.RequirementsDTO;
import com.orionbus.service.routeinfo.constants.DiscountType;
import org.springframework.util.CollectionUtils;

public class J3RouteDetailsDiscountMapper {

  private J3RouteDetailsDiscountMapper() {}

  public static DiscountsDTO buildDiscounts(J3RouteResponse novaRouteResponse) {
    var discountsDTO = new DiscountsDTO();

    buildFixedSeats(novaRouteResponse, discountsDTO);

    if (isValidDiscounts(novaRouteResponse)) {
      buildFreeSeats(novaRouteResponse, discountsDTO);
    }

    if (!CollectionUtils.isEmpty(discountsDTO.getSeats())) {
      return discountsDTO;
    }

    return null;
  }

  public static Discount payloadToDiscount(DiscountDTO value) {
    var requirements = value.getRequirements();
    return new Discount(
        value.getPrice(),
        value.getPercentage(),
        value.getType(),
        value.getCategoryId(),
        value.getElderly(),
        value.getYoung(),
        value.getPersonWithDisability(),
        value.getGrantingAuthority(),
        value.getMinimumAgeElderly(),
        value.getAmount(),
        // TODO atualmente o valor de amount está vindo como totalAssentosLivre. Como melhoria deve
        // ser calculado o valor correto com base na quantidade de assentos livres e ocupados
        value.getAmount(),
        value.getOccupiedSeats(),
        value.getFixed(),
        new Requirements(
            requirements.getName(),
            requirements.getDocument(),
            requirements.getPhone(),
            requirements.getDateBirth(),
            requirements.getAddress(),
            requirements.getEmail(),
            requirements.getSameDocument(),
            requirements.getMultipleDiscounts(),
            requirements.getYoungIdNumber(),
            requirements.getFreePassNumber()));
  }

  public static void buildFixedSeats(J3RouteResponse novaRouteResponse, DiscountsDTO discountsDTO) {
    if (!CollectionUtils.isEmpty(novaRouteResponse.getLayout().getSection().getItem())) {
      novaRouteResponse
          .getLayout()
          .getSection()
          .getItem()
          .forEach(
              item -> {
                if (isSeatsWithDiscounts(item)) {
                  item.getSeat()
                      .getDiscounts()
                      .getDiscount()
                      .forEach(
                          discount -> {
                            var discountDTO = buildDiscount(discount);
                            discountsDTO.addFixedSeatDiscount(discountDTO);
                          });
                }
              });
    }
  }

  public static void buildFreeSeats(J3RouteResponse novaRouteResponse, DiscountsDTO discountsDTO) {
    if (isValidDiscounts(novaRouteResponse)) {
      novaRouteResponse
          .getDiscounts()
          .getDiscount()
          .forEach(
              discount -> {
                var existentFixedDiscount = discountsDTO.getSeats().get(getDiscountName(discount));
                if (existentFixedDiscount == null
                    || !discount.getPercentage().equals(existentFixedDiscount.getPercentage())) {
                  var discountDTO = buildDiscount(discount);
                  discountsDTO.addFreeSeatDiscount(discountDTO);
                }
              });
    }
  }

  public static DiscountDTO buildDiscount(J3RouteDiscount discount) {
    var type = DiscountType.getTypeEnum(discount.getTypeUpperCase()).name();
    return DiscountDTO.builder()
        .price(discount.getPrice())
        .elderly(discount.getElderly())
        .young(discount.getYoung())
        .personWithDisability(discount.getPersonWithDisability())
        .grantingAuthority(discount.getGrantingAuthority())
        .minimumAgeElderly(discount.getMinimumAgeElderly())
        .percentage(discount.getPercentage())
        .discountName(getDiscountName(discount))
        .type(type)
        .categoryId(discount.getCategoryId())
        .amount(discount.getAmount())
        .occupiedSeats(discount.getOccupiedSeats())
        .requirements(buildRequirements(discount))
        .build();
  }

  public static RequirementsDTO buildRequirements(J3RouteDiscount discount) {
    return RequirementsDTO.builder()
        .name(discount.getRequireName())
        .document(discount.getRequireDocument())
        .phone(discount.getRequirePhone())
        .dateBirth(isRequiredDateBirth(discount))
        .address(discount.getRequireAddress())
        .email(discount.getRequireEmail())
        .sameDocument(discount.getAllowSameDocSale())
        .multipleDiscounts(discount.getAllowTwoDiscountSale())
        .youngIdNumber(isRequiredYoungIdNumber(discount))
        .freePassNumber(isRequiredFreePassNumber(discount))
        .build();
  }

  public static boolean isRequiredDateBirth(J3RouteDiscount discount) {
    var type = discount.getTypeUpperCase();
    return (discount.getRequireBirthDate() != null && discount.getRequireBirthDate())
        || DiscountType.ELDERLY.getDescription().contains(type)
        || DiscountType.YOUNG_ID.getDescription().contains(type)
        || DiscountType.FREE_PASS.getDescription().contains(type);
  }

  public static boolean isRequiredYoungIdNumber(J3RouteDiscount discount) {
    return (discount.getRequireYoungIdNumber() != null && discount.getRequireYoungIdNumber())
        || DiscountType.YOUNG_ID.getDescription().contains(discount.getTypeUpperCase());
  }

  public static boolean isRequiredFreePassNumber(J3RouteDiscount discount) {
    return (discount.getRequireFreePassNumber() != null && discount.getRequireFreePassNumber())
        || DiscountType.FREE_PASS.getDescription().contains(discount.getTypeUpperCase());
  }

  public static boolean isValidDiscounts(J3RouteResponse novaRouteResponse) {
    return novaRouteResponse.getDiscounts() != null
        && !CollectionUtils.isEmpty(novaRouteResponse.getDiscounts().getDiscount())
        && novaRouteResponse.getDiscounts().getDiscount().get(0).getCategoryId() != null;
  }

  public static boolean isSeatsWithDiscounts(J3RouteLayoutSectionItem item) {
    return item.getSeat().getDiscounts() != null
        && !CollectionUtils.isEmpty(item.getSeat().getDiscounts().getDiscount())
        && item.getSeat().getDiscounts().getDiscount().get(0).getCategoryId() != null;
  }

  public static String getDiscountName(J3RouteDiscount discount) {
    var name = DiscountType.getTypeEnum(discount.getTypeUpperCase()).getValue();
    if (discount.getPercentage().equals(100.0)) {
      name += "FullPrice";
    } else {
      name += "PartialPrice";
    }
    return name;
  }
}
