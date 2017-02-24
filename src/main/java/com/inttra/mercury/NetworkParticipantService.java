package com.inttra.mercury;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.health.AppHealthCheck;
import com.inttra.mercury.health.MongoDBHealthCheck;
import com.inttra.mercury.resources.ICountryResource;
import com.inttra.mercury.resources.ILocationResource;
import com.inttra.mercury.resources.INetworkParticipantResource;
import com.inttra.mercury.resources.ISubdivisionResource;
import io.dropwizard.Application;
import io.dropwizard.setup.Environment;


/**
 * Represents a DropWizard web service that operates on
 * {@link com.inttra.mercury.model.networkparticipant.NetworkParticipant} resources.
 */
public class NetworkParticipantService extends Application<NetworkParticipantServiceConfiguration> {

    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {
        new NetworkParticipantService().run(args);
    }


    /**
     * Starts the instance of the service.
     *
     * @param configuration Unused.
     * @param environment Operating environment in which the jersey web service is registered.
     * @throws Exception if something goes wrong.
     */
    public void run(
          NetworkParticipantServiceConfiguration configuration,
          Environment environment) throws Exception {
        final Injector injector = Guice.createInjector(new AppInjector());

        ICountryResource countryWebServiceResource = injector.getInstance(ICountryResource.class);
        ILocationResource locationWebServiceResource = injector
              .getInstance(ILocationResource.class);
        INetworkParticipantResource networkParticipantWebServiceResource = injector
              .getInstance(INetworkParticipantResource.class);
        ISubdivisionResource subdivisionWebServiceResource = injector
              .getInstance(ISubdivisionResource.class);

        environment.jersey().register(countryWebServiceResource);
        environment.jersey().register(locationWebServiceResource);
        environment.jersey().register(networkParticipantWebServiceResource);
        environment.jersey().register(subdivisionWebServiceResource);

        ITransact dbTransaction = injector.getInstance(ITransact.class);

        environment.healthChecks().register("Basic functionality", new AppHealthCheck());
        environment.healthChecks().register("MongoDB connectivity",
              new MongoDBHealthCheck(dbTransaction));
    }
}
