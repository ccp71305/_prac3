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

    @XmlElement(name = "Context")
    private Context context;

    @XmlElement(name = "Code")
    private String code;

    @XmlElement(name = "Description")
    private String description;

    @XmlElement(name = "Severity")
    private Severity severity;

    @XmlElement(name = "Detail")
    private List<String> detailList;
}
