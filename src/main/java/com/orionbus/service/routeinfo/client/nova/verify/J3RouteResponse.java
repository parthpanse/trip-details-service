package com.orionbus.service.routeinfo.client.nova.verify;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;
import java.math.BigDecimal;
import javax.xml.datatype.XMLGregorianCalendar;
import lombok.Data;

@Data
@XmlRootElement(name = "viagem")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(
    name = "",
    propOrder = {
      "departure",
      "arrival",
      "company",
      "serviceMessage",
      "destiny",
      "currency",
      "price",
      "discounts",
      "bpe",
      "layout"
    })
public class J3RouteResponse {

  @XmlAttribute(name = "origem")
  private String origin;

  @XmlAttribute(name = "data")
  @XmlSchemaType(name = "dateTime")
  private XMLGregorianCalendar date;

  @XmlAttribute(name = "servico")
  private String service;

  @XmlAttribute(name = "grupo")
  private String group;

  @XmlAttribute(name = "extra")
  private String extra;

  @XmlElement(name = "saida", required = true)
  private J3RouteDeparture departure;

  @XmlElement(name = "chegada", required = true)
  private J3RouteArrival arrival;

  @XmlElement(name = "empresa", required = true)
  private String company;

  @XmlElement(name = "mensagem-servico", required = true)
  private String serviceMessage;

  @XmlElement(name = "destino", required = true)
  private String destiny;

  @XmlElement(name = "moeda", required = true)
  private String currency;

  @XmlElement(name = "preco", required = true)
  private BigDecimal price;

  @XmlElement(name = "gratuidades")
  J3RouteDiscounts discounts;

  @XmlElement(name = "bpe")
  private Boolean bpe;

  @XmlElement(required = true)
  private J3RouteLayout layout;
}
