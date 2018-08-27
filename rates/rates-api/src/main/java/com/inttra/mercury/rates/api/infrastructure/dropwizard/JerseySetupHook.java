package com.inttra.mercury.rates.api.infrastructure.dropwizard;

import com.fasterxml.jackson.jaxrs.xml.JacksonJaxbXMLProvider;
import com.google.inject.Injector;
import com.inttra.mercury.PostSetupHook;
import io.dropwizard.setup.Environment;
import org.glassfish.jersey.media.multipart.MultiPartFeature;

/**
 * Adds dropwizard support for rates submitted as xml/file.
 */
public final class JerseySetupHook implements PostSetupHook<RatesApplicationConfig> {

    @Override
    public void apply(RatesApplicationConfig configuration, Environment environment, Injector injector) {
        JacksonJaxbXMLProvider provider = injector.getInstance(JacksonJaxbXMLProvider.class);
        environment.jersey().getResourceConfig().register(provider);
        environment.jersey().register(MultiPartFeature.class);
    }
}
