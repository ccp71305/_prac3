package com.inttra.mercury.connections.service;

import com.google.common.io.Files;
import com.google.inject.Inject;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.connections.model.LOAFile;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.CompanyInfo;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldType;
import com.inttra.mercury.connections.utils.ConnectionsEmailConstants;
import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import lombok.extern.slf4j.Slf4j;

import java.sql.Date;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
public class EmailSender {
    
    public static final String REPLY_TO_ADDRESS = "replyToAddress";
    public static final String HAS_ATTACHMENT = "hasAttachment";
    public static final String ATTACHMENT_TYPE = "attachmentType";
    public static final String ATTACHMENT_STREAM = "attachmentStream";
    public static final String FILE_NAME = "fileName";
    private final EmailService emailService;
    private final MailConfig mailConfig;

    @Inject
    public EmailSender(EmailService emailService, ApplicationConfiguration applicationConfiguration) {
        this.emailService = emailService;
        this.mailConfig = applicationConfiguration.getMailConfig();
        if (this.emailService == null) {
            throw new IllegalArgumentException("emailService must not be null");
        }
    }

    public boolean sendConnectionRequestCarrierEmail(CarrierConnectionRequest connectionRequest, List<String> recipientEmailAddresses) {
        if(recipientEmailAddresses != null && !recipientEmailAddresses.isEmpty()) {
            if (ConnectionRequestStatusType.DE_MAPPED.equals(connectionRequest.getStatus().getType())) {
                return sendEmail(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CUSTOMER_DEMAPPED_EMAIL,
                        recipientEmailAddresses, buildVariables(connectionRequest, false));
            }
            return sendEmail(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CARRIER_EMAIL,
                    recipientEmailAddresses, buildVariables(connectionRequest, true));
        }
        return false;
    }

    public boolean sendConnectionRequestCustomerEmail(CarrierConnectionRequest carrierConnectionRequest, List<String> recipientEmailAddresses) {
        if (carrierConnectionRequest.isSendNotification()) {
            switch (carrierConnectionRequest.getStatus().getType()) {
                case APPROVED:
                    return sendEmail(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CUSTOMER_APPROVAL_EMAIL,
                            recipientEmailAddresses, buildVariables(carrierConnectionRequest, false));

                case PENDING_ADDITIONAL_INFO:
                    return sendEmail(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CUSTOMER_ADDITIONAL_INFO_EMAIL,
                            recipientEmailAddresses, buildVariables(carrierConnectionRequest, false));

                case DECLINED:
                    return sendEmail(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CUSTOMER_DECLINED_EMAIL,
                            recipientEmailAddresses, buildVariables(carrierConnectionRequest, false));

                default:
                    break;
            }
        }
        return false;
    }

    private boolean sendEmail(String templateName, List<String> recipientEmailAddresses, Map<String, Object> templateVariables) {
        if(recipientEmailAddresses != null && !recipientEmailAddresses.isEmpty()) {
            EmailResultCollector<EmailSendResult> resultCollector = emailService.sendTemplateEmail(templateName,
                    recipientEmailAddresses, templateVariables);
            if(resultCollector != null && resultCollector.getFailedEmailList() != null && !resultCollector.getFailedEmailList().isEmpty()) {
                log.error(String.format("Error while sending  %s email : %s", templateName,
                        resultCollector.getFailedEmailList().stream().map(EmailSendResult::getException)
                                .map(Exception::getMessage).collect(Collectors.joining("|"))));
                return false;
            }
        }
        return true;
    }

    public boolean sendConnectionRequestCarrierReminderEmail(CarrierConnectionRequest connectionRequest, List<String> recipientEmailAddresses) {
        return sendEmail(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CARRIER_REMINDER_EMAIL,
                recipientEmailAddresses, buildVariables(connectionRequest, true));
    }

    private Map<String, Object> buildVariables(CarrierConnectionRequest carrierConnectionRequest, boolean addLOAAsAttachment) {
        Map<String, Object> variables = new HashMap<>();
        if (carrierConnectionRequest != null) {
            variables.put(ConnectionsEmailConstants.LOA_ATTACHED, carrierConnectionRequest.getLoaId() == null ? "no": "yes");

            // DataFields for email:
            List<DataField> emailDataFieldList = new ArrayList<>();
            CompanyInfo customerInfo = carrierConnectionRequest.getCustomerInfo();
            if(customerInfo == null || carrierConnectionRequest.getCarrierInfo() == null) {
               throw new IllegalArgumentException("Customer/Carrier info cannot be NULL for emails");
            }

            emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.LBL_CUSTOMER_NUMBER).fieldValue(customerInfo.getInttraCompanyId().toString()).build());
            emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.LBL_COMPANY).fieldValue(customerInfo.getCompanyName()).build());
            emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.LBL_ADDRESS).fieldValue(customerInfo.getAddress()).build());
            emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.LBL_COUNTRY_NAME).fieldValue(customerInfo.getCountryName()).build());

            // Add requestor info
            emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.LBL_REQUESTOR_FIRST_NAME).fieldValue(carrierConnectionRequest.getNamedDataFieldValue(DataField.REQUESTOR_FIRST_NAME.getFieldName())).build());
            emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.LBL_REQUESTOR_LAST_NAME).fieldValue(carrierConnectionRequest.getNamedDataFieldValue(DataField.REQUESTOR_LAST_NAME.getFieldName())).build());
            emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.LBL_REQUESTOR_CONTACT_NUMBER).fieldValue(carrierConnectionRequest.getNamedDataFieldValue(DataField.REQUESTOR_CONTACT_NUMBER.getFieldName())).build());

            emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.LBL_CONTACT_EMAIL).fieldValue(carrierConnectionRequest.getNamedDataFieldValue(DataField.CUSTOMER_CONTACT_EMAIL.getFieldName())).build());
            if(customerInfo.getCompanyFunctions() != null && !customerInfo.getCompanyFunctions().isEmpty()) {
                emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.LBL_CUSTOMER_TYPE)
                        .fieldValue(customerInfo.getCompanyFunctions().stream().findFirst().orElse("")).build());
            }
            emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.LBL_GOVT_TAX_ID).fieldValue(carrierConnectionRequest.getNamedDataFieldValue(DataField.GOVT_TAX_ID.getFieldName())).build());

            List<DataField> customFields = carrierConnectionRequest.getFields().stream().filter(dField -> DataFieldType.Custom.equals(dField.getFieldType()))
                    .collect(Collectors.toList());
            if(customFields != null && !customFields.isEmpty()) {
                emailDataFieldList.addAll(customFields);
            }

            emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.LBL_CUSTOMER_COMMENTS).fieldValue(carrierConnectionRequest.getNamedDataFieldValue(DataField.CUSTOMER_COMMENTS.getFieldName())).build());

            variables.put(ConnectionsEmailConstants.DATA_FIELDS, emailDataFieldList);
            variables.put(ConnectionsEmailConstants.SERVICE_MODULES, carrierConnectionRequest.getModules());
            variables.put(ConnectionsEmailConstants.FROM_EMAIL_ADDRESS, mailConfig.getSenderEmailAddress());
            variables.put(REPLY_TO_ADDRESS, mailConfig.getReplyToEmailAddress());

            variables.put(ConnectionsEmailConstants.CUSTOMER_COMPANY_NAME, customerInfo.getCompanyName());
            variables.put(ConnectionsEmailConstants.CUSTOMER_COMPANY_ID, customerInfo.getInttraCompanyId());
            variables.put(ConnectionsEmailConstants.CUSTOMER_COUNTRY_NAME, customerInfo.getCountryName());
            variables.put(ConnectionsEmailConstants.CUSTOMER_ADDRESS, customerInfo.getAddress());

            variables.put(ConnectionsEmailConstants.CARRIER_COMPANY_NAME, carrierConnectionRequest.getCarrierInfo().getCompanyName());
            variables.put(ConnectionsEmailConstants.CARRIER_COMMENTS, carrierConnectionRequest.getNamedDataFieldValue(DataField.CARRIER_COMMENTS.getFieldName()));

            int timesCarrierNotified_Reminder =  (carrierConnectionRequest.getTimesCarrierNotified() == null) ? 0 : carrierConnectionRequest.getTimesCarrierNotified();
            variables.put(ConnectionsEmailConstants.TIMES_CARRIER_NOTIFIED, timesCarrierNotified_Reminder + 1); // add one as the request stores the notifications in the past.
            variables.put(ConnectionsEmailConstants.TIME_SINCE_SUBMITTED, getDaysSinceSubmitted(carrierConnectionRequest));

            LOAFile loaFile = carrierConnectionRequest.getLOAFile();
            if(loaFile != null && loaFile.getFile() != null && addLOAAsAttachment) {
                variables.put(HAS_ATTACHMENT, true);
                variables.put(ATTACHMENT_TYPE, Files.getFileExtension(loaFile.getFileName()));
                variables.put(ATTACHMENT_STREAM, loaFile.getFile());
                variables.put(FILE_NAME, loaFile.getFileName());
            }

            if(carrierConnectionRequest.getMappingStatusReasons() != null) {
                variables.put(ConnectionsEmailConstants.MAPPING_STATUS_REASONS, carrierConnectionRequest.getMappingStatusReasons().stream().collect(Collectors.joining(", ")));
            }
        }
        return variables;
    }

    private long getDaysSinceSubmitted(CarrierConnectionRequest carrierConnectionRequest) {
        long milliseconds = Date.from(Instant.now(Clock.systemUTC())).getTime() -  carrierConnectionRequest.getLastModifiedDate().getTime();
        return TimeUnit.DAYS.convert(milliseconds, TimeUnit.MILLISECONDS);
    }
}
