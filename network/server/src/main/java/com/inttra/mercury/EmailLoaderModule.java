package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.inttra.mercury.email.service.EmailTemplatesLoader;

import java.util.List;

public class EmailLoaderModule extends AbstractModule {

    private final List<String> emailTemplateList;

    public EmailLoaderModule(final List<String> emailTemplateList) {
        this.emailTemplateList = emailTemplateList;
    }


    /**
     * Configures a {@link Binder} via the exposed methods.
     */
    @Override
    protected void configure() {
        bind(EmailTemplatesLoader.class).toInstance(new EmailTemplatesLoader(emailTemplateList));
    }
}
