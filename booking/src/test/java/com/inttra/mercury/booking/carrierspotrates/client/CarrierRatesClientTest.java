package com.inttra.mercury.booking.carrierspotrates.client;


import com.inttra.mercury.config.ServiceDefinition;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CarrierRatesClientTest {

    private CarrierRatesClient carrierRatesClient;

    private Client client;

    @Test
    public void getSpotRateOffersForInttraCompanyId() {
        ServiceDefinition serviceDefinition = Mockito.mock(ServiceDefinition.class);
        /*
        Todo - move url to config
         */
        String uri = "https://offers.api-cdt.maersk.com/offers/v2/offers/brand/maeu/departuredate/2019-08-30?";
        Mockito.when(serviceDefinition.getUri()).thenReturn(uri);
        client = ClientBuilder.newClient();
        List<String> containers = new ArrayList<>();
        containers.add("3x20DRY");
        containers.add("2x40HDRY");
        MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.put("originRkstCode", Collections.singletonList("CNTST"));
        params.put("destinationRkstCode", Collections.singletonList("GRPIR"));
        params.put("includeContainerInfo", Collections.singletonList("true"));
        params.put("containers", containers);

        carrierRatesClient = new CarrierRatesClient(client, serviceDefinition);
        Assert.assertNotNull(carrierRatesClient.getSpotRateOffersForInttraCompanyId("802435", params));
    }
}