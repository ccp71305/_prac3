package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@Builder
public class ResponseHeader {

    @XmlElement(name = "SenderId")
    private String senderId;

    @XmlElement(name = "ReceiverId")
    private String receiverId;

    @XmlElement(name = "ResponseId")
    private String responseId;

    @XmlElement(name = "CorrelationId")
    private String correlationId;

    @XmlElement(name = "ResponseDateTimeStamp")
    private Date responseDateTimeStamp;

    @XmlElement(name = "RequestXlogID")
    private BigDecimal requestXlogID;

    @XmlElement(name = "ResponseMessageVersion")
    private String responseMessageVersion;

    @XmlElement(name = "ResponseStatus")
    private ResponseStatus responseStatus;

    @XmlElement(name = "ProcessingExceptions")
    private ProcessingException processingException;


}
