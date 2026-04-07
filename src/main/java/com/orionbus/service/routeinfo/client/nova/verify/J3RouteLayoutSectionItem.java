package com.orionbus.service.routeinfo.client.nova.verify;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;

import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import lombok.Data;

@Data
@XmlAccessorType(FIELD)
@XmlType(
    name = "itemType",
    propOrder = {"seat"})
public class J3RouteLayoutSectionItem {

  @XmlAttribute(name = "x")
  private Integer x;

  @XmlAttribute(name = "y")
  private Integer y;

  @XmlAttribute(name = "z", required = false)
  private Integer z;

  @XmlElement(name = "assento", required = true)
  private J3RouteLayoutSectionItemSeat seat;
}
