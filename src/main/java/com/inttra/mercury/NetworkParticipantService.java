package com.inttra.mercury;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.resources.INetworkParticipantResource;
import io.dropwizard.Application;
import io.dropwizard.setup.Environment;


/**
 * Represents a DropWizard web service that serves
 * {@link com.inttra.mercury.model.networkparticipant.impl.NetworkParticipant} resources.
 */
public class NetworkParticipantService extends Application<NetworkParticipantServiceConfiguration> {

  /**
   * Main entry point to the service application.
   *
   * @param args program argument, passed along as-is to the service.
   *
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
   *
   * @throws Exception if something goes wrong.
   */
  public void run(
      NetworkParticipantServiceConfiguration configuration,
      Environment environment) throws Exception {
    final Injector injector = Guice.createInjector(new AppInjector());
    INetworkParticipantResource webServiceResource =
        injector.getInstance(INetworkParticipantResource.class);

    environment.jersey().register(webServiceResource);
  }
}
