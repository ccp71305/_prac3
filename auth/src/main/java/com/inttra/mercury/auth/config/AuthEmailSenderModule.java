package com.inttra.mercury.auth.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.factory.EmailClientFactory;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;

/**
 * Guice module for binding EmailService to SesEmailServiceImpl using cloud-sdk-aws.
 * Migrated from AWS SDK 1.x to AWS SDK 2.x for auth service email functionality.
 *
 * @since 1.0
 */
@Slf4j
public final class AuthEmailSenderModule extends AbstractModule {
    private final AuthServiceConfig authServiceConfig;
    private final Environment environment;

    /**
     * Immutable list of email template resource filenames to be loaded by the EmailClientFactory.
     * These correspond to Handlebars/JSON template definition files packaged with the application.
     */
    private final List<String> emailTemplateList = Arrays.asList(
            "ActivateUserEmailTemplate.json",
            "MigrateUserEmailTemplate.json",
            "ChangePasswordConfirmationEmailTemplate.json",
            "MigrationConfirmationEmailTemplate.json",
            "ResetPasswordEmailTemplate.json"
    );

    public AuthEmailSenderModule(final AuthServiceConfig authServiceConfig, final Environment environment) {
        if (authServiceConfig == null) {
            throw new IllegalArgumentException("authServiceConfig must not be null");
        }
        if (environment == null) {
            throw new IllegalArgumentException("environment must not be null");
        }
        this.authServiceConfig = authServiceConfig;
        this.environment = environment;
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
