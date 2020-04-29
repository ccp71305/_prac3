package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.joda.time.DateTime;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import java.math.BigInteger;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class RequestHeaderType {

    @XmlElement(name = "SenderId", required = true)
    private String senderId;

    @XmlElement(name = "ReceiverId", required = true)
    private String receiverId;

    @XmlElement(name = "RequestId", required = true)
    private String requestId;

    @XmlElement(name = "RequestDateTimeStamp", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private DateTime requestDateTimeStamp;

    @XmlElement(name = "RequestType", required = true)
    private RequestTypeValue requestType;

    @XmlElement(name = "RequestTarget", required = true, defaultValue = "Production")
    private RequestTargetValue requestTarget;

    @XmlElement(name = "RequestXlogID", required = true)
    private BigInteger requestXlogID;

    @XmlElement(name = "RequestMessageVersion", required = true)
    private String requestMessageVersion;

    @XmlElement(name = "RequestActionIndicator")
    private RequestActionIndicatorValue requestActionIndicator;

    @XmlElement(name = "TransactionType")
    private TransactionTypeValue transactionType;

    @XmlElement(name = "TransactionChannel")
    private TransactionChannelValue transactionChannel;

    @XmlElement(name = "TransactionVersion")
    private String transactionVersion;

    @XmlElement(name = "TransactionActionIndicator")
    private TransactionActionIndicatorValue transactionActionIndicator;

    @XmlElement(name = "SubmitterID")
    private String submitterID;

    @XmlElement(name = "SubmitterPassword")
    private String submitterPassword;
}
