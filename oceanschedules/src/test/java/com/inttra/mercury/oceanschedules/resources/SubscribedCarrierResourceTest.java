package com.inttra.mercury.oceanschedules.resources;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;


/**
 * Unit tests for the TestCarrierResource class
 * 
 */
@RunWith(JMockit.class)
public class SubscribedCarrierResourceTest {

    private final static ObjectMapper objectMapper = new ObjectMapper();
    private SubscribedCarrierResource subscribedCarrierResource;

    @Mocked
    private CarrierService carrierService;

    public SubscribedCarrierResourceTest() {
    }


    /**
     * Positive Test
     * - Carrier are configured
     * - Carrier List can be retrieved from Network Services
     * Expecting list of configured carriers (List of Carrier Data)
     */
    @Test
    public void testValidRequest() {
        List<CarrierData> osCarriers = createCarrierDataList();

        new Expectations() {{
            carrierService.getCarriers(); result = osCarriers;
        }};

        subscribedCarrierResource = new SubscribedCarrierResource(carrierService);
        Response response = subscribedCarrierResource.get();
        ArrayList<String> root = (ArrayList<String> )response.getEntity();
        assertEquals("Expected 200 on successful response", 200, response.getStatus());
        assertEquals(3, root.size());
    }

    private List<CarrierData> createCarrierDataList() {
        return Arrays.asList(
                createCarrierData("1", "MAEU", Arrays.asList("API")),
                createCarrierData("2", "CMDU", Arrays.asList("API", "EDI")),
                createCarrierData("3", "SUDU", Arrays.asList("EDI")),
                createCarrierData("4", "APLU", Arrays.asList("API", "EDI")),
                createCarrierData("5", "CA20", Arrays.asList("EDI"))
        );
    }

    private CarrierData createCarrierData(String carrierId, String scac, List<String> connections) {
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId(carrierId);
        carrierData.setScacCode(scac);
        carrierData.setOsDataSourceType(connections);
        return carrierData;
    }
}
