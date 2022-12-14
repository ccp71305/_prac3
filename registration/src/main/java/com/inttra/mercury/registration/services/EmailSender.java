package com.inttra.mercury.registration.services;

import com.google.inject.Inject;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailResultCollector;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.registration.exceptions.SendEmailException;
import com.inttra.mercury.registration.model.EmailType;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.networkservices.uiconfiguration.UIConfigurationService;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class EmailSender {

    private TemplateEmailSender templateEmailSender;
    private EmailSenderConfig emailSenderConfig;
    private UIConfigurationService uiConfigurationService;

    @Inject
    public EmailSender(TemplateEmailSender templateEmailSender,
                       EmailSenderConfig emailSenderConfig,
                       UIConfigurationService uiConfigurationService) {
        this.templateEmailSender = templateEmailSender;
        this.emailSenderConfig = emailSenderConfig;
        this.uiConfigurationService = uiConfigurationService;
    }
    
    public void sendEmail(RegistrationDetail registrationDetail, EmailType emailType) {
        EmailResultCollector<EmailSendResult> resultCollector = templateEmailSender.sendTemplateEmail(emailType.getTemplateName(),
                Collections.singletonList(registrationDetail.getBusinessEmail()), buildEmailVariables(registrationDetail));
        if(resultCollector != null && resultCollector.getFailedEmailList() != null && !resultCollector.getFailedEmailList().isEmpty()) {
            throw new SendEmailException(String.format("Error while welcome sending email to %s : %s", registrationDetail.getBusinessEmail(),
                    resultCollector.getFailedEmailList().get(0).getException().getMessage()));
        }
    }

    private Map<String, Object> buildEmailVariables(RegistrationDetail registrationDetail) {
        Map<String, Object> emailVariables = new HashMap<>();

        emailVariables.put(EmailContants.COMPANY_NAME, registrationDetail.getCompanyName());
        emailVariables.put(EmailContants.PREFFERED_LANGUAGE, registrationDetail.getPreferredLanguage());
        emailVariables.put(EmailContants.SOURCE_EMAIL, emailSenderConfig.getSourceEmail());

        emailVariables.put(EmailContants.USER_FULL_NAME, registrationDetail.getUserFullName());
        emailVariables.put(EmailContants.STREET_ADDRESS, String.join(", ",
            Arrays.asList(registrationDetail.getStreetAddress(), registrationDetail.getStreetAddress2())
                    .stream().filter(Objects::nonNull).collect(Collectors.toList())));
        emailVariables.put(EmailContants.CITY_NAME, registrationDetail.getCityName());
        emailVariables.put(EmailContants.COUNTRY_NAME, registrationDetail.getCountryName());
        emailVariables.put(EmailContants.PHONE_NUMBER, registrationDetail.getPhoneNumber());
        emailVariables.put(EmailContants.INTTRA_COMPANY_ID, registrationDetail.getInttraCompanyId());

        String carrierConnectionsV2EnabledValue = uiConfigurationService.getCarrierConnectionsV2Configuration() ? "yes" : "no";
        emailVariables.put(EmailContants.CARRIER_CONNECTION_V2_ENABLED, carrierConnectionsV2EnabledValue);

        return emailVariables;
    }
}
