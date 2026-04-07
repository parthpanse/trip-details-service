package com.orionbus.service.routeinfo.client.nova.verify;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;

import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import lombok.Data;

@Data
@XmlAccessorType(FIELD)
@XmlType(
    name = "layoutType",
    propOrder = {"section"})
public class J3RouteLayout {

  @XmlElement(name = "secao", required = true)
  private J3RouteLayoutSection section;
}
