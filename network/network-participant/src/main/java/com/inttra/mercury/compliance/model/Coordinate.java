package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class Coordinate {

    @XmlElement(name = "Phone", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private List<String> phoneList;

    @XmlElement(name = "Fax", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private List<String> faxList;

    @XmlElement(name = "Email", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private List<String> emailList;

    @XmlElement(name = "WebSite", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private List<String> websiteList;
}
