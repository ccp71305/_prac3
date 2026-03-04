package com.inttra.mercury.webbl.email;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.factory.EmailClientFactory;
import com.inttra.mercury.webbl.config.WebBLConfig;

import java.util.List;

/**
 * Guice module that provides the cloud-sdk {@link EmailService} for SES email sending.
 * Replaces the legacy email-sender library's EmailSenderModule.
 */
public class WebBLEmailModule extends AbstractModule {

    private static final List<String> EMAIL_TEMPLATES = List.of(
            "SuccessTemplate.json", "ErrorTemplate.json"
    );

    private final WebBLConfig config;

    public WebBLEmailModule(WebBLConfig config) {
        this.config = config;
    }

    @Override
    protected void configure() {
        // Bindings provided via @Provides methods
    }

    @Provides
    @Singleton
    public EmailService provideEmailService() {
        return EmailClientFactory.createDefaultSesClient(EMAIL_TEMPLATES);
    }

    @Provides
    @Named("sourceEmail")
    @Singleton
    public String provideSourceEmail() {
        return config.getEmailSenderConfig().getSourceEmail();
    }
}
