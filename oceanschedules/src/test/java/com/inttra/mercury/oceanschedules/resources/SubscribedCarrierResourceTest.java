package com.inttra.mercury.oceanschedules.resources;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    /**
     * Negative Test
     * Issues with accessing network is the only way for a failure to occur
     * MercuryOSServiceException would be thrown in this case (or any unhandled exception)
     */
    @Test(expected = MercuryOSServiceException.class)
    public void testExceptionReponse() {
        new Expectations() {{
            carrierService.getCarriers(); result = new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND);
        }};

        subscribedCarrierResource = new SubscribedCarrierResource(carrierService);
        Response response = subscribedCarrierResource.get();
    }

    private List<CarrierData> createCarrierDataList() {
        return Arrays.asList(
                createCarrierData("1", "MAEU", new HashSet<String>(Arrays.asList("API"))),
                createCarrierData("2", "CMDU", new HashSet<String>(Arrays.asList("API", "EDI"))),
                createCarrierData("3", "SUDU", new HashSet<String>(Arrays.asList("EDI"))),
                createCarrierData("4", "APLU", new HashSet<String>(Arrays.asList("API", "EDI"))),
                createCarrierData("5", "CA20", new HashSet<String>(Arrays.asList("EDI")))
        );
    }

    private CarrierData createCarrierData(String carrierId, String scac, Set<String> connections) {
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId(carrierId);
        carrierData.setScacCode(scac);
        carrierData.setOsDataSourceType(connections);
        return carrierData;
    }
}
