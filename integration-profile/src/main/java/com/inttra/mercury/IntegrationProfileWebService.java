package com.inttra.mercury;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.resources.IIntegrationProfileFormatResource;
import com.inttra.mercury.resources.IIntegrationProfileResource;
import io.dropwizard.Application;
import io.dropwizard.setup.Environment;


/**
 * Represents a DropWizard web service that serves
 * {@link IntegrationProfile} and {@link IntegrationProfileFormat} resources.
 */
public class IntegrationProfileWebService extends
      Application<IntegrationProfileWebServiceConfiguration> {

    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {
        new IntegrationProfileWebService().run(args);
    }


    /**
     * Starts the instance of the service.
     *
     * @param configuration Unused.
     * @param environment   Operating environment in which the jersey web service is registered.
     * @throws Exception if something goes wrong.
     */
    public void run(
          IntegrationProfileWebServiceConfiguration configuration,
          Environment environment) throws Exception {
        final Injector injector = Guice.createInjector(new AppInjector());

        IIntegrationProfileResource webServiceResource =
              injector.getInstance(IIntegrationProfileResource.class);
        IIntegrationProfileFormatResource webServiceResource1 =
              injector.getInstance(IIntegrationProfileFormatResource.class);

        environment.jersey().register(webServiceResource);
        environment.jersey().register(webServiceResource1);
    }
}
