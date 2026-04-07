package com.orionbus.service.routeinfo.client.nova.verify;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;

import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@Data
@XmlRootElement(name = "error")
@XmlAccessorType(FIELD)
public class J3RouteResponseError {

  @XmlAttribute(name = "id")
  private String id;

  @XmlAttribute(name = "mensagem")
  private String message;

  @XmlAttribute(name = "requisicaoTransacao")
  private String transactionId;
}
