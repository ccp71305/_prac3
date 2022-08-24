package com.inttra.mercury.selfservicereportsengine.email.service;

import com.google.inject.Inject;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailResultCollector;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.selfservicereportsengine.email.constants.EmailContants;
import com.inttra.mercury.selfservicereportsengine.email.enums.EmailType;
import com.inttra.mercury.selfservicereportsengine.email.exceptions.SendEmailException;
import com.inttra.mercury.selfservicereportsengine.email.model.EmailParams;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class EmailSender {

    private TemplateEmailSender templateEmailSender;

    private EmailSenderConfig emailSenderConfig;

    @Inject
    public EmailSender(TemplateEmailSender templateEmailSender, EmailSenderConfig emailSenderConfig) {
        this.templateEmailSender = templateEmailSender;
        this.emailSenderConfig = emailSenderConfig;
    }

    public void sendEmail(EmailParams emailParams) {
        EmailResultCollector<EmailSendResult> resultCollector = templateEmailSender.sendTemplateEmail(emailParams.getEmailType().getTemplateName(),
                new ArrayList<>(emailParams.getEmailAddress()), buildEmailVariables(emailParams));
        if(resultCollector != null && resultCollector.getFailedEmailList() != null && !resultCollector.getFailedEmailList().isEmpty()) {
            throw new SendEmailException(String.format("Error while welcome sending email to %s : %s", resultCollector.getFailedEmailListAsString(),
                    resultCollector.getFailedEmailList().get(0).getException().getMessage()));
        }
    }


    public Map<String, Object> buildEmailVariables(EmailParams emailParams) {
        Map<String, Object> emailVariables = new HashMap<>();
        switch(emailParams.getEmailType()){
            case DnD:
                emailVariables.put(EmailContants.USER_FULL_NAME,emailParams.getCreatorName());
        }
        emailVariables.put(EmailContants.PREFFERED_LANGUAGE, emailParams.getPreferredLanguage());
        emailVariables.put(EmailContants.SOURCE_EMAIL, this.emailSenderConfig.getSourceEmail());
        return emailVariables;
    }

}
