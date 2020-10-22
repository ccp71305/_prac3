package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import javax.validation.Valid;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import java.math.BigDecimal;
import java.util.Date;

import static com.inttra.mercury.compliance.model.Constants.XML_NAMESPACE_COMPLIANCE;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class RequestHeader {

    @XmlElement(name = "Mock", namespace = XML_NAMESPACE_COMPLIANCE)
    private String mock;

    @XmlElement(name = "SenderId", namespace = XML_NAMESPACE_COMPLIANCE)
    private String senderId;

    @XmlElement(name = "ReceiverId", namespace = XML_NAMESPACE_COMPLIANCE)
    private String receiverId;

    @XmlElement(name = "RequestId", namespace = XML_NAMESPACE_COMPLIANCE)
    private String requestId;

    @XmlElement(name = "RequestDateTimeStamp", namespace = XML_NAMESPACE_COMPLIANCE, required = true)
    private Date requestDateTimeStamp;

    @XmlElement(name = "RequestType", namespace = XML_NAMESPACE_COMPLIANCE, required = true)
    private RequestType requestType;

    @XmlElement(name = "RequestTarget", namespace = XML_NAMESPACE_COMPLIANCE, required = true)
    private RequestTargetType requestTarget;

    @XmlElement(name = "RequestXlogID", namespace = XML_NAMESPACE_COMPLIANCE, required = true)
    @NonNull
    @Valid
    private BigDecimal requestXlogID;

    @XmlElement(name = "RequestMessageVersion", namespace = XML_NAMESPACE_COMPLIANCE)
    private String requestMessageVersion;

    @XmlElement(name = "RequestActionIndicator", namespace = XML_NAMESPACE_COMPLIANCE, required = true)
    private RequestActionIndicatorType requestActionIndicator;

    @XmlElement(name = "TransactionType", namespace = XML_NAMESPACE_COMPLIANCE)
    private TransactionType transactionType;

    @XmlElement(name = "TransactionChannel", namespace = XML_NAMESPACE_COMPLIANCE, required = true)
    private TransactionChannelType transactionChannel;

    @XmlElement(name = "TransactionVersion", namespace = XML_NAMESPACE_COMPLIANCE)
    private String transactionVersion;

    @XmlElement(name = "TransactionActionIndicator", namespace = XML_NAMESPACE_COMPLIANCE)
    private TransactionActionIndicator transactionActionIndicator;

    @XmlElement(name = "SubmitterId", namespace = XML_NAMESPACE_COMPLIANCE)
    private String submitterId;

    @XmlElement(name = "SubmitterPassword", namespace = XML_NAMESPACE_COMPLIANCE)
    private String submitterPassword;
}
