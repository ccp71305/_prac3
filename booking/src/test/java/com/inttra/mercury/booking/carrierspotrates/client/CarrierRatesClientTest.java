package com.inttra.mercury.booking.carrierspotrates.client;


import com.inttra.mercury.config.ServiceDefinition;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import javax.ws.rs.client.Client;

public class CarrierRatesClientTest {

    private CarrierRatesClient carrierRatesClient;

    @Test
    public void getSpotRateOffersForInttraCompanyId() {
        Client client = Mockito.mock(Client.class);
        ServiceDefinition serviceDefinition = Mockito.mock(ServiceDefinition.class);
        /*
        Todo
         */
        Mockito.when(serviceDefinition.getUri()).thenReturn("");

        carrierRatesClient = new CarrierRatesClient(client, serviceDefinition);
        Assert.assertNotNull(carrierRatesClient.getSpotRateOffersForInttraCompanyId("802435", null));
    }
}