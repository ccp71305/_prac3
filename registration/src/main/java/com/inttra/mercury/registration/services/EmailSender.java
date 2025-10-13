package com.inttra.mercury.registration.services;

import com.google.inject.Inject;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.registration.config.EnvironmentConfig;
import com.inttra.mercury.registration.config.RegistrationConfig;
import com.inttra.mercury.registration.exceptions.SendEmailException;
import com.inttra.mercury.registration.model.EmailType;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.networkservices.uiconfiguration.UIConfigurationService;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
public class EmailSender {

    private final EmailService emailService;
    private final UIConfigurationService uiConfigurationService;
    private final EnvironmentConfig environmentConfig;
    private final RegistrationConfig registrationConfig;

    @Inject
    public EmailSender(EmailService emailService,
                       RegistrationConfig registrationConfig,
                       UIConfigurationService uiConfigurationService) {
        if (emailService == null) {
            throw new IllegalArgumentException("emailService must not be null");
        }
        if (registrationConfig == null) {
            throw new IllegalArgumentException("registrationConfig must not be null");
        }
        if (uiConfigurationService == null) {
            throw new IllegalArgumentException("uiConfigurationService must not be null");
        }
        this.emailService = emailService;
        this.environmentConfig = registrationConfig.getEnvironmentConfig();
        this.registrationConfig = registrationConfig;
        this.uiConfigurationService = uiConfigurationService;
    }
    
    public void sendEmail(RegistrationDetail registrationDetail, EmailType emailType) {
        EmailResultCollector<EmailSendResult> resultCollector = emailService.sendTemplateEmail(
                emailType.getTemplateName(),
                Collections.singletonList(registrationDetail.getBusinessEmail()),
                buildEmailVariables(registrationDetail));
        if (resultCollector != null && resultCollector.getFailedEmailList() != null && !resultCollector.getFailedEmailList().isEmpty()) {
            throw new SendEmailException(String.format("Error sending email to %s : %s", registrationDetail.getBusinessEmail(),
                    resultCollector.getFailedEmailList().get(0).getException().getMessage()));
        }
    }

    private Map<String, Object> buildEmailVariables(RegistrationDetail registrationDetail) {
        Map<String, Object> emailVariables = new HashMap<>();
    emailVariables.put(EmailContants.COMPANY_NAME, registrationDetail.getCompanyName());
    emailVariables.put(EmailContants.PREFFERED_LANGUAGE, registrationDetail.getPreferredLanguage());
    emailVariables.put(EmailContants.SOURCE_EMAIL, registrationConfig.getEmailSenderConfig().getSourceEmail());
    emailVariables.put(EmailContants.USER_FULL_NAME, registrationDetail.getUserFullName());
    emailVariables.put(EmailContants.STREET_ADDRESS, Stream.of(registrationDetail.getStreetAddress(), registrationDetail.getStreetAddress2())
        .filter(Objects::nonNull)
        .collect(Collectors.joining(", ")));
    emailVariables.put(EmailContants.CITY_NAME, registrationDetail.getCityName());
    emailVariables.put(EmailContants.COUNTRY_NAME, registrationDetail.getCountryName());
    emailVariables.put(EmailContants.PHONE_NUMBER, registrationDetail.getPhoneNumber());
    emailVariables.put(EmailContants.INTTRA_COMPANY_ID, registrationDetail.getInttraCompanyId());
    String carrierConnectionsV2EnabledValue = uiConfigurationService.getCarrierConnectionsV2Configuration() ? "yes" : "no";
    emailVariables.put(EmailContants.CARRIER_CONNECTION_V2_ENABLED, carrierConnectionsV2EnabledValue);
    emailVariables.put(EmailContants.SHIPMENT_PORTAL_URL, environmentConfig.getShipmentPortalURL());
    emailVariables.put(EmailContants.MY_ADMIN_URL, environmentConfig.getMyAdminPortalURL());
    emailVariables.put(EmailContants.MY_ADMIN_HARMONIZED_URL, environmentConfig.getMyAdminHarmonizedPortalURL());
        return emailVariables;
    }
}
