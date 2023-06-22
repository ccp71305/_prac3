package com.inttra.mercury.watermill.bookingaperak.grpc;

import com.inttra.mercury.messaging.model.MetaData;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@Data
@Slf4j
@AllArgsConstructor
public class MessageKeys {
    private String messageId;
    private String sqsRecipientId;
    private long requestSentTime;
    private MetaData metaData;
    private String inttraReferenceNumber;
    private String shipmentId;
    private String bookingState;
    private String protoName;
}
