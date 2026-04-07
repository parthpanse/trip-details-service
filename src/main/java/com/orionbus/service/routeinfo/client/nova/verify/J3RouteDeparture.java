package com.orionbus.service.routeinfo.client.nova.verify;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;

import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@XmlAccessorType(FIELD)
@XmlType(name = "saidaType")
public class J3RouteDeparture {

  @XmlAttribute(name = "dia")
  private Integer day;

  @XmlAttribute(name = "hora")
  @XmlSchemaType(name = "time")
  private String hour;

  private XMLGregorianCalendar time;

  public XMLGregorianCalendar getTime() throws DatatypeConfigurationException {
    if (this.time == null) {
      String formattedHour = getFormattedHour(this.hour);
      this.time = DatatypeFactory.newInstance().newXMLGregorianCalendar(formattedHour);
    }
    return this.time;
  }

  private String getFormattedHour(String baseHour) {
    return addLeadingZeroIfNecessary(baseHour) + ":00";
  }

  private String addLeadingZeroIfNecessary(String baseHour) {
    if (baseHour.length() == 4) {
      baseHour = "0" + baseHour;
    }

    return baseHour;
  }
}
