package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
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
@Builder
public class ResponseHeader {

    @XmlElement(name = "SenderId", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private String senderId;

    @XmlElement(name = "ReceiverId", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private String receiverId;

    @XmlElement(name = "ResponseId", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private String responseId;

    @XmlElement(name = "CorrelationId", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private String correlationId;

    @XmlElement(name = "ResponseDateTimeStamp", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private Date responseDateTimeStamp;

    @XmlElement(name = "RequestXlogID", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private BigDecimal requestXlogID;

    @XmlElement(name = "ResponseMessageVersion", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private String responseMessageVersion;

    @XmlElement(name = "ResponseStatus", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private ResponseStatus responseStatus;

    @XmlElement(name = "ProcessingExceptions", namespace = Constants.XML_NAMESPACE_COMPLIANCE)
    private ProcessingException processingException;


}
