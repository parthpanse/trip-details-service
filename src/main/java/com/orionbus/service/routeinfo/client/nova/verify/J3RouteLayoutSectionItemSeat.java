package com.orionbus.service.routeinfo.client.nova.verify;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;

import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import lombok.Data;

@Data
@XmlAccessorType(FIELD)
@XmlType(name = "assentoType")
public class J3RouteLayoutSectionItemSeat {

  @XmlAttribute(name = "ocupado")
  private Integer busy;

  @XmlAttribute(name = "tipo")
  private String type;

  @XmlAttribute(name = "numero")
  private String number;

  @XmlElement(name = "gratuidades")
  J3RouteDiscounts discounts;

  public boolean isBusy() {
    return busy.equals(0);
  }
}
