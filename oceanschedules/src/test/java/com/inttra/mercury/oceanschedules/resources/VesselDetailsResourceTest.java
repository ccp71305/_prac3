package com.inttra.mercury.oceanschedules.resources;

import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.model.VesselDetails;
import com.inttra.mercury.oceanschedules.service.VesselDetailsService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VesselDetailsResourceTest {

    @Mock
    private VesselDetailsService vesselDetailsService;

    private VesselDetailsResource vesselDetailsResource;

    @BeforeEach
    void setUp() {
        vesselDetailsResource = new VesselDetailsResource(vesselDetailsService);
    }

    @Test
    void testGet_Success() throws IOException {
        String imoNumber = "IMO1234567";
        VesselDetails vesselDetails = new VesselDetails();
        vesselDetails.setVesselId(1);
        vesselDetails.setVesselName("Test Vessel");
        vesselDetails.setImoNumber(imoNumber);
        vesselDetails.setOwner("Test Owner");
        vesselDetails.setOperator("Test Operator");
        vesselDetails.setFlag("US");
        vesselDetails.setCallSign("TEST123");
        vesselDetails.setYearBuilt("2020");
        vesselDetails.setTeuCount(5000);
        vesselDetails.setGrossTonnage(50000.5f);
        vesselDetails.setNetTonnage(30000.5f);
        vesselDetails.setLength(300.0f);
        vesselDetails.setWidth(40.0f);
        vesselDetails.setCarbonFootprint("Low");

        when(vesselDetailsService.getVesselDetails(imoNumber))
                .thenReturn(Optional.of(vesselDetails));

        Response response = vesselDetailsResource.get(imoNumber);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertNotNull(response.getEntity());
        VesselDetails resultDetails = (VesselDetails) response.getEntity();
        assertEquals(imoNumber, resultDetails.getImoNumber());
        assertEquals("Test Vessel", resultDetails.getVesselName());
        assertEquals(1, resultDetails.getVesselId());
        verify(vesselDetailsService).getVesselDetails(imoNumber);
    }

    @Test
    void testGet_NoContent() throws IOException {
        String imoNumber = "IMO9999999";

        when(vesselDetailsService.getVesselDetails(imoNumber))
                .thenReturn(Optional.empty());

        Response response = vesselDetailsResource.get(imoNumber);

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        assertNull(response.getEntity());
        verify(vesselDetailsService).getVesselDetails(imoNumber);
    }

    @Test
    void testGet_ThrowsIOException() throws IOException {
        String imoNumber = "IMO1234567";

        when(vesselDetailsService.getVesselDetails(imoNumber))
                .thenThrow(new IOException("Test IO Exception"));

        assertThrows(MercuryOSServiceException.class,
                () -> vesselDetailsResource.get(imoNumber));
        verify(vesselDetailsService).getVesselDetails(imoNumber);
    }

    @Test
    void testGet_WithNullImoNumber() throws IOException {
        when(vesselDetailsService.getVesselDetails(null))
                .thenReturn(Optional.empty());

        Response response = vesselDetailsResource.get(null);

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(vesselDetailsService).getVesselDetails(null);
    }

    @Test
    void testGet_WithEmptyImoNumber() throws IOException {
        String imoNumber = "";

        when(vesselDetailsService.getVesselDetails(imoNumber))
                .thenReturn(Optional.empty());

        Response response = vesselDetailsResource.get(imoNumber);

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(vesselDetailsService).getVesselDetails(imoNumber);
    }

    @Test
    void testGet_WithCompleteVesselDetails() throws IOException {
        String imoNumber = "IMO7654321";
        VesselDetails vesselDetails = new VesselDetails();
        vesselDetails.setVesselId(100);
        vesselDetails.setVesselName("Ocean Explorer");
        vesselDetails.setImoNumber(imoNumber);
        vesselDetails.setOwner("Maritime Corp");
        vesselDetails.setOperator("Shipping Lines");
        vesselDetails.setFlag("GB");
        vesselDetails.setCallSign("OCEAN1");
        vesselDetails.setYearBuilt("2015");
        vesselDetails.setTeuCount(10000);
        vesselDetails.setGrossTonnage(100000.75f);
        vesselDetails.setNetTonnage(60000.25f);
        vesselDetails.setLength(400.5f);
        vesselDetails.setWidth(50.5f);
        vesselDetails.setCarbonFootprint("Medium");

        when(vesselDetailsService.getVesselDetails(imoNumber))
                .thenReturn(Optional.of(vesselDetails));

        Response response = vesselDetailsResource.get(imoNumber);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        VesselDetails resultDetails = (VesselDetails) response.getEntity();
        assertEquals(100, resultDetails.getVesselId());
        assertEquals("Ocean Explorer", resultDetails.getVesselName());
        assertEquals("Maritime Corp", resultDetails.getOwner());
        assertEquals("Shipping Lines", resultDetails.getOperator());
        assertEquals("GB", resultDetails.getFlag());
        assertEquals("OCEAN1", resultDetails.getCallSign());
        assertEquals("2015", resultDetails.getYearBuilt());
        assertEquals(10000, resultDetails.getTeuCount());
        assertEquals(100000.75f, resultDetails.getGrossTonnage(), 0.01f);
        assertEquals(60000.25f, resultDetails.getNetTonnage(), 0.01f);
        assertEquals(400.5f, resultDetails.getLength(), 0.01f);
        assertEquals(50.5f, resultDetails.getWidth(), 0.01f);
        assertEquals("Medium", resultDetails.getCarbonFootprint());
    }

    @Test
    void testGet_ServiceCalledWithCorrectParameter() throws IOException {
        String imoNumber = "IMO1111111";

        when(vesselDetailsService.getVesselDetails(imoNumber))
                .thenReturn(Optional.empty());

        vesselDetailsResource.get(imoNumber);

        verify(vesselDetailsService, times(1)).getVesselDetails(imoNumber);
        verifyNoMoreInteractions(vesselDetailsService);
    }

    @Test
    void testGet_MultipleCallsWithDifferentImoNumbers() throws IOException {
        String imoNumber1 = "IMO1234567";
        String imoNumber2 = "IMO7654321";
        VesselDetails vessel1 = new VesselDetails();
        vessel1.setImoNumber(imoNumber1);
        VesselDetails vessel2 = new VesselDetails();
        vessel2.setImoNumber(imoNumber2);

        when(vesselDetailsService.getVesselDetails(imoNumber1))
                .thenReturn(Optional.of(vessel1));
        when(vesselDetailsService.getVesselDetails(imoNumber2))
                .thenReturn(Optional.of(vessel2));

        Response response1 = vesselDetailsResource.get(imoNumber1);
        Response response2 = vesselDetailsResource.get(imoNumber2);

        assertEquals(Response.Status.OK.getStatusCode(), response1.getStatus());
        assertEquals(Response.Status.OK.getStatusCode(), response2.getStatus());
        assertEquals(imoNumber1, ((VesselDetails) response1.getEntity()).getImoNumber());
        assertEquals(imoNumber2, ((VesselDetails) response2.getEntity()).getImoNumber());
        verify(vesselDetailsService).getVesselDetails(imoNumber1);
        verify(vesselDetailsService).getVesselDetails(imoNumber2);
    }

    @Test
    void testGet_ExceptionMessagePropagation() throws IOException {
        String imoNumber = "IMO1234567";
        IOException ioException = new IOException("Network error occurred");

        when(vesselDetailsService.getVesselDetails(imoNumber))
                .thenThrow(ioException);

        MercuryOSServiceException exception = assertThrows(
                MercuryOSServiceException.class,
                () -> vesselDetailsResource.get(imoNumber)
        );

        assertNotNull(exception);
        verify(vesselDetailsService).getVesselDetails(imoNumber);
    }

    @Test
    void testGet_WithMinimalVesselDetails() throws IOException {
        String imoNumber = "IMO5555555";
        VesselDetails vesselDetails = new VesselDetails();
        vesselDetails.setImoNumber(imoNumber);
        vesselDetails.setVesselName("Minimal Vessel");

        when(vesselDetailsService.getVesselDetails(imoNumber))
                .thenReturn(Optional.of(vesselDetails));

        Response response = vesselDetailsResource.get(imoNumber);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        VesselDetails resultDetails = (VesselDetails) response.getEntity();
        assertEquals(imoNumber, resultDetails.getImoNumber());
        assertEquals("Minimal Vessel", resultDetails.getVesselName());
        assertEquals(0, resultDetails.getVesselId());
        assertNull(resultDetails.getOwner());
    }
}
