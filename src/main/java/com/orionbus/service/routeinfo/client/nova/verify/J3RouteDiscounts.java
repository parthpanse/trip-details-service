package com.orionbus.service.routeinfo.client.nova.verify;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;

import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import java.util.List;
import lombok.Data;

@Data
@XmlAccessorType(FIELD)
@XmlType(
    name = "gratuidadesType",
    propOrder = {"discount"})
public class J3RouteDiscounts {

  @XmlElement(name = "gratuidade")
  List<J3RouteDiscount> discount;
}
