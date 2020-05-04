package com.inttra.mercury.compliance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseHeader {
    private String senderId;
    private String receiverId;
    private String responseId;
    private String correlationId;
    private Date responseDateTimeStamp;
    private BigDecimal requestXlogID;
    private String responseMessageVersion;
    private ResponseStatus responseStatus;


}
