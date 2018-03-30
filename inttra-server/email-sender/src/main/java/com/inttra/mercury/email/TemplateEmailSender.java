package com.inttra.mercury.email;

import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.model.EmailTemplate;

import java.util.Collection;
import java.util.Map;

public interface TemplateEmailSender {

    EmailSendResult sendTemplateEmail(String templateName, String toEmail, String toName, Map<String, Object> vars);

    void addGlobalVar(String key, Object val);

    void setWhitelist(Collection<String> whitelist);
}