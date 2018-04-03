package com.inttra.mercury.email.service;

import com.inttra.mercury.email.model.EmailSendResult;

import java.util.Map;

public interface TemplateEmailSender {

    EmailSendResult sendTemplateEmail(String templateName,
                                      String toEmail,
                                      String toName,
                                      Map<String, Object> vars);

}