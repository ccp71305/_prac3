package com.inttra.mercury.webbl.outbound.email;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.cloudsdk.notification.workflow.MetaData;
import com.inttra.mercury.webbl.inbound.pdf.WebBLPDFInboundProcessorTask;
import com.inttra.mercury.webbl.model.BLContract;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.model.TransactionParty;
import com.inttra.mercury.webbl.model.types.CompanyPartyType;
import com.inttra.mercury.webbl.util.Json;
import com.inttra.mercury.webbl.validation.ValidationError;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;


/**
 * Sends outbound email notifications for WebBL processing results.
 * <p>
 * Migrated from the legacy email-sender library to cloud-sdk SES (AWS SDK 2.x).
 * Uses {@link EmailService} from cloud-sdk-api for template-based email sending.
 * </p>
 */
@Singleton
@Slf4j
public class OutboundEmailSender {
    private final EmailService emailService;
    private final String sourceEmail;

    @Inject
    public OutboundEmailSender(EmailService emailService,
                               @Named("sourceEmail") String sourceEmail) {
        this.emailService = emailService;
        this.sourceEmail = sourceEmail;
    }

    public EmailResultCollector<EmailSendResult> sendSuccessEmail(List<String> recipients,
                                                                  BLVersion blVersion,
                                                                  Boolean isIncludeHTMLAttachment,
                                                                  MetaData metaData) {
        if (recipients == null || recipients.isEmpty()) {
            return null;
        }
        Map<String, Object> vars;
        EmailResultCollector<EmailSendResult> sendResults;
        BLContract contract = Json.fromJsonString(blVersion.getMessage(), BLContract.class);
        vars = new HashMap<>();
        vars.put("Subject", String.format("%s Bill #%s (vessel: %s, voyage: %s) New Document Available", getCarrierName(contract), blVersion.getBlNumber(), contract.getTransports().get(0).getVesselName(), contract.getTransports().get(0).getConveyanceNumber()));
        vars.put("blNumber", blVersion.getBlNumber());
        vars.put("carrierName", getCarrierName(contract));
        vars.put("sourceEmail", sourceEmail);
        vars.put("documentReceivedDate", getDocumentReceivedDate(metaData));
        vars.put("IsIncludeHTMLAttachment", isIncludeHTMLAttachment);
        sendResults = emailService.sendTemplateEmail("SuccessTemplate", recipients, vars);


        return sendResults;
    }

    private String getDocumentReceivedDate(MetaData metaData) {
        String date = metaData.getProjections().get("inftpfilepickuptime");
        try {
            DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");
            DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("E, MMM dd, yyyy 'at' HH:mm z", Locale.ENGLISH);
            LocalDateTime localDateTime = LocalDateTime.parse(date, inputFormatter);
            ZonedDateTime gmtDateTime = ZonedDateTime.of(localDateTime, ZoneId.of("GMT"));
            return gmtDateTime.format(outputFormatter);
        } catch (Exception e) {
            log.info("Invalid date format for inftpfilepickuptime : {}", date);
            return date;
        }

    }

    private String getCarrierName(BLContract contract) {
        Optional<TransactionParty> carrier = contract.getParties().stream().filter(transactionParty -> transactionParty.getPartyRole() == CompanyPartyType.Carrier).findFirst();
        if (carrier.isPresent() && StringUtils.isNotBlank(carrier.get().getPartyName())) {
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
        vars.put("Subject", "Error Detected - Invalid Web B/L File: " + originalFileName);
        vars.put("fileName", originalFileName);
        vars.put("IsIncludeHTMLAttachment", isIncludeHTMLAttachment);
        vars.put("sourceEmail", sourceEmail);
        vars.put("validationErrors", errors);
        vars.put("workflowId", metaData.getWorkflowId());
        vars.put("scacCode", scacCode.isPresent() ? scacCode.get() : "");
        sendResults = emailService.sendTemplateEmail("ErrorTemplate", recipients, vars);

        return sendResults;
    }
}
