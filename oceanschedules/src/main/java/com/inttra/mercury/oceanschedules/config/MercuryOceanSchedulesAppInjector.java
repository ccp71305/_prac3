package com.inttra.mercury.oceanschedules.config;

import com.google.inject.AbstractModule;
import javax.ws.rs.client.Client;
import org.glassfish.jersey.client.JerseyClient;

/**
 * dropwizard App Injector for configuration of class binding
 *
 */
public class MercuryOceanSchedulesAppInjector extends AbstractModule {

    @Override
    protected void configure() {
        bind(Client.class).to(JerseyClient.class);
    }

}
