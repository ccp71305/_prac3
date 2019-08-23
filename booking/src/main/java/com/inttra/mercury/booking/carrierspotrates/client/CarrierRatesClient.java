package com.inttra.mercury.booking.carrierspotrates.client;

import com.inttra.mercury.booking.carrierspotrates.model.Offer;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import javax.ws.rs.client.Client;
import java.util.List;

@Singleton
@Slf4j
public class CarrierRatesClient {
    private final String SERVICE_KEY = "client";

    private final ServiceDefinition definition;
    private final Client client;
    private List<Offer> offers;

    @Inject
    public CarrierRatesClient(Client client,
                              @Named(SERVICE_KEY) ServiceDefinition definition) {
        this.client = client;
        this.definition = definition;
    }

    @ExternalCall(maxAttempts = 2)
    public List<Offer> getSpotRateOffersForInttraCompanyId(String inttraCompanyId) {
        /* Todo
        Build offers object
         */
        return offers;
    }
}
