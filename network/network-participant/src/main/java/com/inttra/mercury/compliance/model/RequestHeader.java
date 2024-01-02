package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import jakarta.validation.Valid;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class RequestHeader {

    @XmlElement(name = "Mock")
    private String mock;

    @XmlElement(name = "SenderId")
    private String senderId;

    @XmlElement(name = "ReceiverId")
    private String receiverId;

    @XmlElement(name = "RequestId")
    private String requestId;

    @XmlElement(name = "RequestDateTimeStamp", required = true)
    private Date requestDateTimeStamp;

    @XmlElement(name = "RequestType", required = true)
    private RequestType requestType;

    @XmlElement(name = "RequestTarget", required = true)
    private RequestTargetType requestTarget;

    @XmlElement(name = "RequestXlogID", required = true)
    @NonNull
    @Valid
    private BigDecimal requestXlogID;

    @XmlElement(name = "RequestMessageVersion")
    private String requestMessageVersion;

    @XmlElement(name = "RequestActionIndicator", required = true)
    private RequestActionIndicatorType requestActionIndicator;

    @XmlElement(name = "TransactionType")
    private TransactionType transactionType;

    @XmlElement(name = "TransactionChannel", required = true)
    private TransactionChannelType transactionChannel;

    @XmlElement(name = "TransactionVersion")
    private String transactionVersion;

    @XmlElement(name = "TransactionActionIndicator")
    private TransactionActionIndicator transactionActionIndicator;

    @XmlElement(name = "SubmitterId")
    private String submitterId;

    @XmlElement(name = "SubmitterPassword")
    private String submitterPassword;
}
