package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class ExceptionType {

    @XmlElement(name = "Context", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private Context context;

    @XmlElement(name = "Code", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private String code;

    @XmlElement(name = "Description", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private String description;

    @XmlElement(name = "Severity", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private Severity severity;

    @XmlElement(name = "Detail", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private List<String> detailList;
}
