package com.orionbus.service.routeinfo.client.nova.verify;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;

import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@XmlAccessorType(FIELD)
@XmlType(
    name = "secaoType",
    propOrder = {"item"})
public class J3RouteLayoutSection {

  @XmlAttribute(name = "nome")
  private String name;

  @XmlElement(required = true)
  private List<J3RouteLayoutSectionItem> item;

  public List<J3RouteLayoutSectionItem> getItem() {
    if (item == null) {
      item = new ArrayList<>();
    }

    return item;
  }
}
