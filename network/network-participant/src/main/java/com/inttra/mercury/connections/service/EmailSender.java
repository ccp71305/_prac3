package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.CompanyInfo;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.utils.ConnectionsEmailConstants;
import com.inttra.mercury.email.constants.EmailContants;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.service.EmailResultCollector;
import com.inttra.mercury.email.service.TemplateEmailSender;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class EmailSender {

    private TemplateEmailSender templateEmailSender;
    private MailConfig mailConfig;

    @Inject
    public EmailSender(TemplateEmailSender templateEmailSender, ApplicationConfiguration applicationConfiguration) {
        this.templateEmailSender = templateEmailSender;
        this.mailConfig = applicationConfiguration.getMailConfig();
    }

    public boolean sendConnectionRequestCarrierEmail(CarrierConnectionRequest connectionRequest, List<String> recipientEmailAddresses) {
        if(connectionRequest.getNotificationEmailAddresses() != null && !connectionRequest.getNotificationEmailAddresses().isEmpty()) {
            EmailResultCollector<EmailSendResult> resultCollector = templateEmailSender.sendTemplateEmail(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CARRIER_EMAIL,
                    recipientEmailAddresses, buildVariables(connectionRequest));
            if(resultCollector != null && resultCollector.getFailedEmailList() != null && !resultCollector.getFailedEmailList().isEmpty()) {
                log.error(String.format("Error while sending ConnectionRequest Email to carrier to %s : %s", connectionRequest.getNotificationEmailAddressesAsString(),
                        resultCollector.getFailedEmailList().get(0).getException().getMessage()));
                return false;
            }
        }
        return true;
    }

    private Map<String, Object> buildVariables(CarrierConnectionRequest carrierConnectionRequest) {
        Map<String, Object> variables = new HashMap<>();
        if (carrierConnectionRequest != null) {
            variables.put(ConnectionsEmailConstants.LOA_ATTACHED, carrierConnectionRequest.getLoaId() == null ? "No": "Yes");

            // DataFields for email:
            List<DataField> emailDataFieldList = new ArrayList<>();
            CompanyInfo customerInfo = carrierConnectionRequest.getCustomerInfo();
            if(customerInfo != null) {
                emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.CUSTOMER_NUMBER).fieldValue(customerInfo.getInttraCompanyId().toString()).build());
                emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.COMPANY).fieldValue(customerInfo.getCompanyName()).build());
                emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.ADDRESS).fieldValue(customerInfo.getAddress()).build());
                emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.CUSTOMER_COUNTRY_NAME).fieldValue(customerInfo.getCountryName()).build());
                emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.CONTACT_EMAIL).fieldValue(customerInfo.getContactEmail()).build());
                if(customerInfo.getCompanyFunctions() != null && !customerInfo.getCompanyFunctions().isEmpty()) {
                    emailDataFieldList.add(DataField.builder().displayName(ConnectionsEmailConstants.CUSTOMER_TYPE)
                            .fieldValue(customerInfo.getCompanyFunctions().stream().findFirst().orElse("")).build());
                }
            }

            emailDataFieldList.addAll(carrierConnectionRequest.getFields()); // Add existing fields

            variables.put(ConnectionsEmailConstants.DATA_FIELDS, emailDataFieldList);
            variables.put(ConnectionsEmailConstants.SERVICE_MODULES, carrierConnectionRequest.getModules());
            variables.put(ConnectionsEmailConstants.FROM_EMAIL_ADDRESS, mailConfig.getSenderEmailAddress());
            variables.put(EmailContants.REPLY_TO_ADDRESS, mailConfig.getReplyToEmailAddress());

            if (carrierConnectionRequest.getCustomerInfo() != null) {
                variables.put(ConnectionsEmailConstants.CUSTOMER_COMPANY_NAME, carrierConnectionRequest.getCustomerInfo().getCompanyName());
                variables.put(ConnectionsEmailConstants.CUSTOMER_COMPANY_ID, carrierConnectionRequest.getCustomerInfo().getInttraCompanyId());
                variables.put(ConnectionsEmailConstants.CUSTOMER_COUNTRY_NAME, carrierConnectionRequest.getCustomerInfo().getCountryName());
            }

            if (carrierConnectionRequest.getCarrierInfo() != null) {
                variables.put(ConnectionsEmailConstants.CARRIER_COMPANY_NAME, carrierConnectionRequest.getCarrierInfo().getCompanyName());
            }
        }
        return variables;
    }
}
