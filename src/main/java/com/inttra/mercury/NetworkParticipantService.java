package com.inttra.mercury;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.resources.INetworkParticipantResource;
import com.yammer.dropwizard.Service;
import com.yammer.dropwizard.config.Bootstrap;
import com.yammer.dropwizard.config.Environment;


/**
 *
 */
public class NetworkParticipantService extends Service<NetworkParticipantServiceConfiguration> {

  public static void main(final String[] args) throws Exception {
    new NetworkParticipantService().run(args);
  }

  @Override
  public void initialize(
      final Bootstrap<NetworkParticipantServiceConfiguration> bootstrap) {

  }

  @Override
  public void run(
      final NetworkParticipantServiceConfiguration configuration,
      final Environment environment)
      throws Exception {

    final Injector injector = Guice.createInjector(new AppInjector());
    INetworkParticipantResource webServiceResource = injector.getInstance(INetworkParticipantResource.class);

    environment.addResource(webServiceResource);
  }
}
