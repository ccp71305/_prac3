package com.inttra.mercury.booking.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.factory.EmailClientFactory;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;

/**
 * Guice module for binding EmailService to SesEmailServiceImpl using cloud-sdk-aws.
 * Migrated from AWS SDK 1.x {@code EmailSenderModule} to AWS SDK 2.x for booking service email functionality.
 * <p>
 * </p>
 *
 * @since 1.0
 */
@Slf4j
public final class BookingEmailSenderModule extends AbstractModule {

    private final BookingConfig bookingConfig;
    private final Environment environment;

    /**
     * Immutable list of email template resource filenames to be loaded by the EmailClientFactory.
     * These correspond to Handlebars/JSON template definition files packaged with the application.
     */
    private static final List<String> EMAIL_TEMPLATE_LIST = Arrays.asList(
            "RequestAmendTemplate.json",
            "CancelTemplate.json",
            "DeclineReplaceTemplate.json",
            "InternalErrorTemplate.json",
            "PendingConfirmTemplate.json",
            "ValidationErrorTemplate.json"
    );

    public BookingEmailSenderModule(final BookingConfig bookingConfig, final Environment environment) {
        if (bookingConfig == null) {
            throw new IllegalArgumentException("bookingConfig must not be null");
        }
        if (environment == null) {
            throw new IllegalArgumentException("environment must not be null");
        }
        this.bookingConfig = bookingConfig;
        this.environment = environment;
    }

    @Provides
    @Singleton
    public EmailService provideEmailService() {
        log.info("Creating Booking EmailService with templates list {}", EMAIL_TEMPLATE_LIST);
        return EmailClientFactory.createDefaultSesClient(EMAIL_TEMPLATE_LIST);
    }
}
