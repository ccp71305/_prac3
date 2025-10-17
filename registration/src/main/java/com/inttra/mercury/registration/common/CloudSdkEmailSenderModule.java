package com.inttra.mercury.registration.common;

import com.google.inject.AbstractModule;
import com.inttra.mercury.cloudsdk.email.factory.EmailClientFactory;
import com.inttra.mercury.registration.config.RegistrationConfig;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;

/**
 * Guice module for binding EmailService to SesEmailServiceImpl using cloud-sdk-aws.
 * @since 1.0
 */
@Slf4j
public final class CloudSdkEmailSenderModule extends AbstractModule {
    private final RegistrationConfig registrationConfig;
    private final Environment environment;
    /**
     * Immutable list of email template resource filenames to be loaded by the EmailClientFactory.
     * These correspond to Handlebars/JSON template definition files packaged with the application.
     */
    private final List<String> emailTemplateList = Arrays.asList(
            "WelcomeEmailTemplate.json",
            "OnHoldEmailTemplate.json",
            "ApprovedEmailTemplate.json",
            "Declined_Duplicate_AccountEmailTemplate.json",
            "Declined_No_ResponseEmailTemplate.json",
            "Declined_UserAddedEmailTemplate.json"
    );

    public CloudSdkEmailSenderModule(final RegistrationConfig registrationConfig, final Environment environment) {
        if (registrationConfig == null) {
            throw new IllegalArgumentException("registrationConfig must not be null");
        }
        if (environment == null) {
            throw new IllegalArgumentException("environment must not be null");
        }
        this.registrationConfig = registrationConfig;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(RegistrationConfig.class).toInstance(registrationConfig);
    }

    @Provides
    @Singleton
    public EmailService provideEmailService() {
        // Use the overloaded factory method that accepts a list of template files.
        // If the list is empty, the factory falls back to default loader behavior.
        log.info("Creating EmailService with templates list {}", emailTemplateList);
        return EmailClientFactory.createDefaultSesClient(emailTemplateList);
    }
}
