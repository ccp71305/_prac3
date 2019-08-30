package com.inttra.mercury.booking.carrierspotrates.client;


import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.config.ServiceDefinition;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.core.MultivaluedHashMap;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CarrierRatesClientTest {

    private CarrierRatesClient carrierRatesClient;
    private Client client;

    @Test
    public void getSpotRateOffersForInttraCompanyId() {

        String departureDateNextMonth = String.valueOf(LocalDate.now().plusDays(10));

        String uri = String.format("https://offers.api-cdt.maersk.com/offers/v2/offers/brand/maeu/departuredate/%s?", departureDateNextMonth);

        ServiceDefinition serviceDefinition = Mockito.mock(ServiceDefinition.class);
        Mockito.when(serviceDefinition.getUri()).thenReturn(uri);

        BookingConfig bookingConfig = Mockito.mock(BookingConfig.class);
        Mockito.when(bookingConfig.getMaerskAPIToken()).thenReturn("Atmosphere atmosphere_app_id=inttra-y7Mg3CNEhyWX6VDWSUwEjNfHaYNg8Wcw");

        Map<String, List<String>> carriersWithSpotRateOffers = new HashMap<>();
        carriersWithSpotRateOffers.put("carrierCompanyIds", Collections.singletonList("800000"));

        Mockito.when(bookingConfig.getSpotRatesConfig()).thenReturn(carriersWithSpotRateOffers);

        client = ClientBuilder.newClient();
        String paramsStr = "originRkstCode=CNTST&destinationRkstCode=GRPIR&includeContainerInfo=true&containers=3x20DRY&containers=2x40HDRY";

        carrierRatesClient = new CarrierRatesClient(client, serviceDefinition, bookingConfig);
        Assert.assertNotNull(carrierRatesClient.getSpotRateOffersForInttraCompanyId("800000", paramsStr));
    }
}