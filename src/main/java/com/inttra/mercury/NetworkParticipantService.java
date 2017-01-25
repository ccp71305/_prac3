package com.inttra.mercury;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.persistence.IPersistenceLayer;
import com.inttra.mercury.resources.NetworkParticipantResource;
import com.yammer.dropwizard.Service;
import com.yammer.dropwizard.config.Bootstrap;
import com.yammer.dropwizard.config.Environment;

public class NetworkParticipantService extends Service<NetworkParticipantServiceConfiguration> {

  public static void main(String[] args) throws Exception {

    new NetworkParticipantService().run(args);
  }

  @Override
  public void initialize(Bootstrap<NetworkParticipantServiceConfiguration> bootstrap) {

  }

  @Override
  public void run(NetworkParticipantServiceConfiguration configuration, Environment environment)
      throws Exception {

    environment.addResource(new NetworkParticipantResource(getPersistenceLayer()));
  }


  private IPersistenceLayer getPersistenceLayer() {
    Injector injector = Guice.createInjector(new AppInjector());
    return injector.getInstance(IPersistenceLayer.class);
  }
}
