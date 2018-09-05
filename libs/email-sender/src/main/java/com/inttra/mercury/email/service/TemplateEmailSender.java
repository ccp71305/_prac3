package com.inttra.mercury.email.service;

import com.inttra.mercury.email.model.EmailSendResult;

import java.util.List;
import java.util.Map;

public interface TemplateEmailSender {

    EmailSendResult sendTemplateEmail(String templateName,
                                      String toEmail,
                                      String toName,
                                      Map<String, Object> vars);

    /**
     * Send same email one for each recipient using bulk send
     */
    EmailSendResult sendTemplateEmail(String templateName,
                                      List<String> toEmails,
                                      Map<String, Object> vars);

}