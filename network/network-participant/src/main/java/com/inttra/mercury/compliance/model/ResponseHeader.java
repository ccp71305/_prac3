package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class ResponseHeader {

    @XmlElement(name = "SenderId", namespace = Constants.XML_NAMESPACE_SHARED)
    private String senderId;

    @XmlElement(name = "ReceiverId", namespace = Constants.XML_NAMESPACE_SHARED)
    private String receiverId;

    @XmlElement(name = "ResponseId", namespace = Constants.XML_NAMESPACE_SHARED)
    private String responseId;

    @XmlElement(name = "CorrelationId", namespace = Constants.XML_NAMESPACE_SHARED)
    private String correlationId;

    @XmlElement(name = "ResponseDateTimeStamp", namespace = Constants.XML_NAMESPACE_SHARED)
    private Date responseDateTimeStamp;

    @XmlElement(name = "RequestXlogID", namespace = Constants.XML_NAMESPACE_SHARED)
    private BigDecimal requestXlogID;

    @XmlElement(name = "ResponseMessageVersion", namespace = Constants.XML_NAMESPACE_SHARED)
    private String responseMessageVersion;

    @XmlElement(name = "ResponseStatus", namespace = Constants.XML_NAMESPACE_SHARED)
    private ResponseStatus responseStatus;

    @XmlElement(name = "ProcessingExceptions", namespace = Constants.XML_NAMESPACE_SHARED)
    private ProcessingException processingException;


}
