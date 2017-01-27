package com.inttra.mercury;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.resources.INetworkParticipantResource;
import io.dropwizard.Application;
import io.dropwizard.setup.Environment;


/**
 *
 */
public class NetworkParticipantService extends Application<NetworkParticipantServiceConfiguration> {

  public static void main(final String[] args) throws Exception {
    new NetworkParticipantService().run(args);
  }


  public void run(NetworkParticipantServiceConfiguration networkParticipantServiceConfiguration,
      Environment environment) throws Exception {
    final Injector injector = Guice.createInjector(new AppInjector());
    INetworkParticipantResource webServiceResource = injector.getInstance(INetworkParticipantResource.class);

    environment.jersey().register(webServiceResource);
  }
}
