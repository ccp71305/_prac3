package com.inttra.mercury.email.service;

import com.inttra.mercury.email.model.EmailSendResult;

import java.util.List;
import java.util.Map;

public interface TemplateEmailSender {

    /**
     * Simple email sender
     */
    EmailSendResult sendTemplateEmail(String templateName,
                                      String toEmail,
                                      String toName,
                                      Map<String, Object> vars);

    /**
     * Raw & Bulk Email Sender
     */
    void sendTemplateEmail(String templateName,
                                      List<String> toEmails,
                                      Map<String, Object> vars,
                                      EmailExceptionAccumulator accumulator
                           );

}
