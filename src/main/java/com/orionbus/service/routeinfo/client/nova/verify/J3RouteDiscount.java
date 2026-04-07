package com.orionbus.service.routeinfo.client.nova.verify;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;

import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlType;
import java.math.BigDecimal;
import lombok.Data;

@Data
@XmlAccessorType(FIELD)
@XmlType(name = "gratuidadeType")
public class J3RouteDiscount {

  @XmlAttribute(name = "id")
  private Integer categoryId;

  @XmlAttribute(name = "descricao")
  private String type;

  @XmlAttribute(name = "idoso")
  private Boolean elderly;

  @XmlAttribute(name = "jovem")
  private Boolean young;

  @XmlAttribute(name = "pcd")
  private Boolean personWithDisability;

  @XmlAttribute(name = "orgaoConcedente")
  private String grantingAuthority;

  @XmlAttribute(name = "idadeMinimaIdoso")
  private Integer minimumAgeElderly;

  @XmlAttribute(name = "assentosMarcados")
  private String bookedSeats;

  @XmlAttribute(name = "percentualDesconto")
  private Double percentage;

  @XmlAttribute(name = "preco")
  private BigDecimal price;

  @XmlAttribute(name = "totalAssentosLivre")
  private Integer amount;

  @XmlAttribute(name = "totalAssentosOcupados")
  private Integer occupiedSeats;

  @XmlAttribute(name = "exigirNome")
  private Boolean requireName;

  @XmlAttribute(name = "exigirDocumento")
  private Boolean requireDocument;

  @XmlAttribute(name = "exigirTelefone")
  private Boolean requirePhone;

  @XmlAttribute(name = "exigirDataNascimento")
  private Boolean requireBirthDate;

  @XmlAttribute(name = "exigirEndereco")
  private Boolean requireAddress;

  @XmlAttribute(name = "exigirEmail")
  private Boolean requireEmail;

  @XmlAttribute(name = "permiteMultiplasReservasDoc")
  private Boolean allowSameDocSale;

  @XmlAttribute(name = "permiteMultiplasGratuidades")
  private Boolean allowTwoDiscountSale;

  @XmlAttribute(name = "exigirNumeroCateirinha")
  private Boolean requireYoungIdNumber;

  @XmlAttribute(name = "exigirNumeroPasseLivre")
  private Boolean requireFreePassNumber;

  public String getTypeUpperCase() {
    return type != null ? type.toUpperCase() : null;
  }
}
