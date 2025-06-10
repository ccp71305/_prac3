package com.inttra.mercury.oceanschedules.process.common.model.external.msc;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class InterchangeType {
    private String interchangeGUID;
    private String interchangeRefNo;
    private String senderId;
    private String senderName;
    private String receiverId;
    private String receiverName;
    private String fileName;
    private String fileCreationDate;
    private int transactionsCount;
    private boolean isTest;
    private String correlationID;
    private String creationDateTime;
}
