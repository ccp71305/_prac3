package com.inttra.mercury.watermill.commons.task;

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
}
