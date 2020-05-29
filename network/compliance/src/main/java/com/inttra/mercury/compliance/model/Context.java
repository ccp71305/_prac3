package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class Context {

    @XmlElement(name = "XrefID", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private BigDecimal xRefId;

    @XmlElement(name = "TransactionType", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private TransactionType transactionType;

    @XmlElement(name = "Context", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private ContextType context;
}
