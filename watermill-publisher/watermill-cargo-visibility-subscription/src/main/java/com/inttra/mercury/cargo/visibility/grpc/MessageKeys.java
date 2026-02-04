package com.inttra.mercury.cargo.visibility.grpc;

import com.inttra.mercury.messaging.model.MetaData;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Data
@Slf4j
@AllArgsConstructor
public class MessageKeys {
    private String messageId;
    private String sqsRecipientId;
    private long requestSentTime;
    private MetaData metaData;
    private String protoName;
    private String bookingNumber;
    private Map<String, String> tokens;
}
