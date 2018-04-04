package com.inttra.mercury.email.model;

import lombok.Builder;
import lombok.Value;

@Builder
@Value
public class EmailSendResult {

    private String messageId;

}