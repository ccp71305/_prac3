package com.inttra.mercury;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MailConfig {
    private String senderEmailAddress;
    private String replyToEmailAddress;
}
