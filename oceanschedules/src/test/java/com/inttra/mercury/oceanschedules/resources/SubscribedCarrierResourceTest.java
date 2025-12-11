package com.inttra.mercury.oceanschedules.resources;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;


/**
 * Unit tests for the TestCarrierResource class
 * 
 */
@ExtendWith(MockitoExtension.class)
public class SubscribedCarrierResourceTest {

    private final static ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private CarrierService carrierService;

    @InjectMocks
    private SubscribedCarrierResource subscribedCarrierResource;


    /**
     * Positive Test
     * Expecting list of configured carriers (List of Carrier Data)
     */
    @Test
    public void testValidRequest() {
        List<CarrierData> osCarriers = createCarrierDataList();

        when(carrierService.getCarriers()).thenReturn(osCarriers);

        Response response = subscribedCarrierResource.get();
        ArrayList<String> root = (ArrayList<String> )response.getEntity();
        assertEquals(200, response.getStatus(), "Expected 200 on successful response");
        assertEquals(3, root.size());
    }

    /**
     * Negative Test
     * Issues with accessing network is the only way for a failure to occur
     * MercuryOSServiceException would be thrown in this case (or any unhandled exception)
     */
    @Test
    public void testExceptionReponse() {
        when(carrierService.getCarriers()).thenThrow(new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND));

        assertThrows(MercuryOSServiceException.class, () -> {
            subscribedCarrierResource.get();
        });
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
