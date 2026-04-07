package com.orionbus.service.routeinfo.constants;

import java.util.Arrays;
import java.util.List;
import lombok.Getter;

@Getter
public enum DiscountType {
  ELDERLY("elderly", List.of("IDOSO")),
  STUDENT("student", List.of("ESTUDANTE")),
  YOUNG_ID("youngId", List.of("ID JOVEM", "JOVEM")),
  FREE_PASS("freePass", Arrays.asList("PCD", "PASSE LIVRE")),
  FREE_PASS_COMPANION("freePassCompanion", List.of("ACOMPANHANTE PASSE LIVRE"));

  private final String value;
  private final List<String> description;

  DiscountType(String value, List<String> description) {
    this.value = value;
    this.description = description;
  }

  public static DiscountType getTypeEnum(String type) {
    if (type != null) {
      for (DiscountType discountType : DiscountType.values()) {
        if (discountType.getDescription().contains(type.toUpperCase())) {
          return discountType;
        }
      }
    }
    return null;
  }
}
