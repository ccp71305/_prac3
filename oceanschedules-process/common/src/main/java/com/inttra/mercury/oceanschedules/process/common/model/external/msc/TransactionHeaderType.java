package com.inttra.mercury.oceanschedules.process.common.model.external.msc;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransactionHeaderType {
    private String transactionGUID;
    private String headerRefNo;
    private String documentRefNo;
    private String senderId;
    private String receiverId;
    private FormatType format;
    private String messageType;
    private CodeDescriptionType purpose;
    private int scheduleSourceId;
    private boolean isCompleted;
    private String responseTypeCode;
    private String creationDateTime;
}
