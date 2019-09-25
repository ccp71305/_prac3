package com.inttra.mercury.booking.carrierspotrates.client;


import com.inttra.mercury.booking.carrierspotrates.model.canonical.Container;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.config.ServiceDefinition;
import org.junit.Assert;
import org.mockito.Mockito;
import org.testng.annotations.Test;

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

    @Test(enabled=false)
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
        List<Container> containers = new ArrayList<>();
        Container container = new Container();
        container.setCount(3);
        container.setTypeCode("20DRY");
        containers.add(container);

        container = new Container();
        container.setCount(2);
        container.setTypeCode("40DRY");
        containers.add(container);

        String originUnLocCode = "CNTST";
        String destinationUnLocCode = "GRPIR";


        carrierRatesClient = new CarrierRatesClient(client, serviceDefinition, bookingConfig);
        Assert.assertNotNull(carrierRatesClient.getSpotRateOffersForInttraCompanyId("800000", "maeu", departureDateNextMonth,
                containers, originUnLocCode, destinationUnLocCode));
    }
}