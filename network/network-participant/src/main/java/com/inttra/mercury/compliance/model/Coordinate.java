package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class Coordinate {

    @XmlElement(name = "Phone")
    private List<String> phoneList;

    @XmlElement(name = "Fax")
    private List<String> faxList;

    @XmlElement(name = "Email")
    private List<String> emailList;

    @XmlElement(name = "WebSite")
    private List<String> websiteList;
}
