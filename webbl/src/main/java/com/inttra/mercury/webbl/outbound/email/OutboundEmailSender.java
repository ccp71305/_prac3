package com.inttra.mercury.webbl.outbound.email;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailResultCollector;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.validation.ValidationError;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Singleton
@Slf4j
public class OutboundEmailSender {
    private final TemplateEmailSender templateEmailSender;
    private final EmailSenderConfig emailSenderConfig;

    @Inject
    public OutboundEmailSender(TemplateEmailSender templateEmailSender,
                               EmailSenderConfig emailSenderConfig) {
        this.templateEmailSender = templateEmailSender;
        this.emailSenderConfig = emailSenderConfig;
    }

    public EmailResultCollector<EmailSendResult> sendSuccessEmail(List<String> recipients,
                                                                  BLVersion blVersion,
                                                                  Boolean isIncludeHTMLAttachment) {
        if (recipients == null || recipients.isEmpty()) {
            return null;
        }
        Map<String, Object> vars;
        EmailResultCollector<EmailSendResult> sendResults;
                vars = new HashMap<>();
                vars.put("Subject", "WebBL ZIP Generated for BL Number : "+blVersion.getBlNumber());
                vars.put("IsIncludeHTMLAttachment",isIncludeHTMLAttachment);
                vars.put("bookingNumber", blVersion.getBookingNumber());
                vars.put("blNumber", blVersion.getBlNumber());
                vars.put("carrier", blVersion.getCarrierId());
                vars.put("sourceEmail", emailSenderConfig.getSourceEmail());
                sendResults =  templateEmailSender.sendTemplateEmail("SuccessTemplate",recipients, vars);


        return sendResults;
    }

    public EmailResultCollector<EmailSendResult> sendErrorEmails(List<String> recipients,
                                                                  List<ValidationError> errors,
                                                                  MetaData metaData,
                                                                  Boolean isIncludeHTMLAttachment) {
        if (recipients == null || recipients.isEmpty()) {
            return null;
        }
        Map<String, Object> vars;
        EmailResultCollector<EmailSendResult> sendResults;
        vars = new HashMap<>();
        vars.put("Subject", "WebBL PDF Processing failed for : "+metaData.getProjections().get("originalFileName"));
        vars.put("IsIncludeHTMLAttachment",isIncludeHTMLAttachment);
        vars.put("sourceEmail", emailSenderConfig.getSourceEmail());
        vars.put("message","WebBL PDF Processing failed for : "+metaData.getProjections().get("originalFileName"));
        vars.put("ValidationErrors",errors);
        vars.put("workflowId",metaData.getWorkflowId());
        sendResults =  templateEmailSender.sendTemplateEmail("ErrorTemplate",recipients, vars);


        return sendResults;
    }
}
