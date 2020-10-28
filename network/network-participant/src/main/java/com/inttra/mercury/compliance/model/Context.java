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

    @XmlElement(name = "XrefID")
    private BigDecimal xRefId;

    @XmlElement(name = "TransactionType")
    private TransactionType transactionType;

    @XmlElement(name = "Context")
    private ContextType context;
}
