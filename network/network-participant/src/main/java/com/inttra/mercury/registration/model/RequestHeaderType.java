package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.datatype.XMLGregorianCalendar;
import java.math.BigInteger;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequestHeaderType {

    @JsonProperty(value = "SenderId", required = true)
    private String senderId;
    @JsonProperty(value = "ReceiverId", required = true)
    private String receiverId;
    @JsonProperty(value = "RequestId", required = true)
    private String requestId;
    @JsonProperty(value = "RequestDateTimeStamp", required = true)
    private XMLGregorianCalendar requestDateTimeStamp;
    @JsonProperty(value = "RequestType", required = true)
    private RequestTypeValue requestType;
    @JsonProperty(value = "RequestTarget", required = true, defaultValue = "Production")
    private RequestTargetValue requestTarget;
    @JsonProperty(value = "RequestXlogID")
    private BigInteger requestXlogID;
    @JsonProperty(value = "RequestMessageVersion", required = true)
    private String requestMessageVersion;
    @JsonProperty(value = "RequestActionIndicator")
    private RequestActionIndicatorValue requestActionIndicator;
    @JsonProperty(value = "TransactionType")
    private TransactionTypeValue transactionType;
    @JsonProperty(value = "TransactionChannel")
    private TransactionChannelValue transactionChannel;
    @JsonProperty(value = "TransactionVersion")
    private String transactionVersion;
    @JsonProperty(value = "TransactionActionIndicator")
    private TransactionActionIndicatorValue transactionActionIndicator;
    @JsonProperty(value = "SubmitterID")
    private String submitterID;
    @JsonProperty(value = "SubmitterPassword")
    private String submitterPassword;
}
