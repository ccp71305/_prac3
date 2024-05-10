package com.inttra.mercury.webbl.outbound.email;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailResultCollector;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.webbl.inbound.pdf.WebBLPDFInboundProcessorTask;
import com.inttra.mercury.webbl.model.BLContract;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.model.TransactionParty;
import com.inttra.mercury.webbl.model.types.CompanyPartyType;
import com.inttra.mercury.webbl.util.Json;
import com.inttra.mercury.webbl.validation.ValidationError;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.ZoneId;
import java.util.*;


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
                                                                  Boolean isIncludeHTMLAttachment,
                                                                  MetaData metaData){
        if (recipients == null || recipients.isEmpty()) {
            return null;
        }
        Map<String, Object> vars;
        EmailResultCollector<EmailSendResult> sendResults;
                BLContract contract = Json.fromJsonString(blVersion.getMessage(), BLContract.class);
                vars = new HashMap<>();
                vars.put("Subject",String.format("%s Bill #%s (vessel: %s, voyage: %s) New Document Available", getCarrierName(contract), blVersion.getBlNumber(),contract.getTransports().get(0).getVesselName(), contract.getTransports().get(0).getConveyanceNumber()));
                vars.put("blNumber", blVersion.getBlNumber());
                vars.put("carrierName", getCarrierName(contract));
                vars.put("sourceEmail", emailSenderConfig.getSourceEmail());
                vars.put("documentReceivedDate", getDocumentReceivedDate(metaData));
                vars.put("IsIncludeHTMLAttachment",isIncludeHTMLAttachment);
                sendResults =  templateEmailSender.sendTemplateEmail("SuccessTemplate",recipients, vars);


        return sendResults;
    }

    private String getDocumentReceivedDate(MetaData metaData) {
        String date = metaData.getProjections().get("inftpfilepickuptime");
        try {
            DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");
            DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("E, MMM dd, yyyy 'at' HH:mm z", Locale.ENGLISH);
            LocalDateTime localDateTime = LocalDateTime.parse(date, inputFormatter);
            ZonedDateTime gmtDateTime = ZonedDateTime.of(localDateTime, ZoneId.of("GMT"));
            return gmtDateTime.format(outputFormatter).toString();
        }
        catch (Exception e){
            log.info("Invalid date format for inftpfilepickuptime : {}", date);
            return date;
        }

    }

    private String getCarrierName(BLContract contract) {
        Optional<TransactionParty> carrier = contract.getParties().stream().filter(transactionParty -> transactionParty.getPartyRole() == CompanyPartyType.Carrier).findFirst();
        if (carrier.isPresent() && StringUtils.isNotBlank(carrier.get().getPartyName())){
            return carrier.get().getPartyName();
        }
        return null;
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
        String originalFileName = metaData.getProjections().get("originalFileName");
        Optional<String> scacCode = WebBLPDFInboundProcessorTask.extractSCACCode(originalFileName);
        vars.put("Subject", "Error Detected - Invalid Web B/L File: "+originalFileName);
        vars.put("fileName", originalFileName);
        vars.put("IsIncludeHTMLAttachment",isIncludeHTMLAttachment);
        vars.put("sourceEmail", emailSenderConfig.getSourceEmail());
        vars.put("validationErrors",errors);
        vars.put("workflowId",metaData.getWorkflowId());
        vars.put("scacCode",scacCode.isPresent()?scacCode.get():"");
        sendResults =  templateEmailSender.sendTemplateEmail("ErrorTemplate",recipients, vars);

        return sendResults;
    }
}
