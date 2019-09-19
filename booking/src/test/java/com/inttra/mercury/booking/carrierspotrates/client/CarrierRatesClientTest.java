package com.inttra.mercury.booking.carrierspotrates.client;


import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.config.ServiceDefinition;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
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

        String uri = "https://offers.api-cdt.maersk.com/offers/v2/offers";

        ServiceDefinition serviceDefinition = Mockito.mock(ServiceDefinition.class);
        Mockito.when(serviceDefinition.getUri()).thenReturn(uri);

        BookingConfig bookingConfig = Mockito.mock(BookingConfig.class);
        Mockito.when(bookingConfig.getMaerskAPIToken()).thenReturn("Atmosphere atmosphere_app_id=inttra-y7Mg3CNEhyWX6VDWSUwEjNfHaYNg8Wcw");
        Mockito.when(bookingConfig.getSpotRatesEnabled()).thenReturn("true");

        Map<String, List<String>> carriersWithSpotRateOffers = new HashMap<>();
        carriersWithSpotRateOffers.put("carrierCompanyIds", Collections.singletonList("800000"));

        Mockito.when(bookingConfig.getSpotRatesConfig()).thenReturn(carriersWithSpotRateOffers);

        client = ClientBuilder.newClient();
        List<String> containers = new ArrayList<>();
        containers.add("3x20DRY");
        containers.add("2x40HDRY");
        String productCode = null;
        String numberOfWeeks = null;
        String originUnLocCode = null;
        String originRkstCode = "CNTST";
        String originGeoId = null;
        String destinationUnLocCode = null;
        String destinationRkstCode = "GRPIR";
        String destinationGeoId = null;

        carrierRatesClient = new CarrierRatesClient(client, serviceDefinition, bookingConfig);
        Assert.assertNotNull(carrierRatesClient.getSpotRateOffersForInttraCompanyId("800000", "maeu", departureDateNextMonth,
                containers, productCode, numberOfWeeks, originUnLocCode, originRkstCode, originGeoId, destinationUnLocCode,
                destinationRkstCode, destinationGeoId));
    }
}