package com.inttra.mercury.externalservice.module;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.inttra.mercury.externalservice.eori.model.EORIValidation;
import com.inttra.mercury.externalservice.eori.model.Validation;
import io.dropwizard.core.setup.Environment;

import javax.xml.namespace.QName;
import java.net.MalformedURLException;
import java.net.URL;

public class ExternalServiceModule extends AbstractModule {
    private final ExternalServiceConfiguration config;
    private final Environment environment;

    public ExternalServiceModule(ExternalServiceConfiguration config,
                                 Environment environment) {
        this.config = config;
        this.environment = environment;
        System.out.println("[ExternalServiceModule] eoriCacheExpirationMinutes from config: " + config.getEoriCacheExpirationMinutes());
    }

    @Provides
    public Validation provideValidation() throws MalformedURLException {
        URL wsdlURL = new URL(config.getEoriUrl());
        QName qName = new QName(
                "http://eori.ws.eos.dds.s/", // Target namespace from WSDL
                "validation" // Service name from WSDL
        );
        return new Validation(wsdlURL, qName);
    }

    @Provides
    public EORIValidation provideEoriValidation(Validation validation) {
        return validation.getEORIValidationImplPort();
    }

    @Provides
    public int provideCacheExpirationMinutes() {
        return config.getEoriCacheExpirationMinutes();
    }

    @Provides
    public ExternalServiceConfiguration provideExternalServiceConfiguration() {
        return config;
    }
}
