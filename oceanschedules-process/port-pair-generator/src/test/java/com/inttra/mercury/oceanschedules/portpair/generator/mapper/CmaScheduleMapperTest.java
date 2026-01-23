package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.service.EnrichmentService;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.APIClient;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.InttraLeg;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class CmaScheduleMapperTest {

    private CmaScheduleMapper cmaScheduleMapper;
    private EnrichmentService enrichmentService;
    private CarrierConfig cmaCarrierConfig;

    @BeforeEach
    public void setUp() {
        PortPairGeneratorConfig config = mock(PortPairGeneratorConfig.class);
        APIClient apiClient = mock(APIClient.class);
        enrichmentService = mock(EnrichmentService.class);
        
        cmaCarrierConfig = new CarrierConfig();
        cmaCarrierConfig.setName("cma");
        cmaCarrierConfig.setScacs(Arrays.asList("CMDU", "ANNU", "CHNL", "APLU"));
        
        cmaScheduleMapper = new CmaScheduleMapper(config, apiClient, cmaCarrierConfig, enrichmentService);
        
        // Mock enrichment service to do nothing
        doNothing().when(enrichmentService).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testGetScacCodes() {
        List<String> scacs = cmaScheduleMapper.getScacCodes();
        
        assertNotNull(scacs);
        assertEquals(4, scacs.size());
        assertTrue(scacs.contains("CMDU"));
        assertTrue(scacs.contains("ANNU"));
        assertTrue(scacs.contains("CHNL"));
        assertTrue(scacs.contains("APLU"));
    }

    @Test
    public void testCreateInttraSchedules_WithDirectSchedule() {
        String jsonResponse = "[{" +
                "\"shippingCompany\":\"0001\"," +
                "\"routingDetails\":[{" +
                "\"pointFrom\":{" +
                "\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"USNYC\"}],\"facility\":{\"facilityType\":\"Shipping Terminal\",\"name\":\"NY Terminal\"}}," +
                "\"departureDateLocal\":\"2024-01-15T10:00:00+00:00\"," +
                "\"cutOff\":{\"portCutoff\":{\"local\":\"2024-01-14T16:00:00+00:00\"},\"standardBookingAcceptance\":{\"local\":\"2024-01-13T12:00:00+00:00\"},\"vgm\":{\"local\":\"2024-01-14T14:00:00+00:00\"},\"shippingInstructionAcceptance\":{\"local\":\"2024-01-14T10:00:00+00:00\"}}" +
                "}," +
                "\"pointTo\":{\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"GBLON\"}],\"facility\":{\"facilityType\":\"Shipping Terminal\",\"name\":\"London Terminal\"}},\"arrivalDateLocal\":\"2024-01-25T14:30:00+00:00\"}," +
                "\"transportation\":{\"meanOfTransport\":\"Vessel\",\"vehicule\":{\"vehiculeType\":\"Vessel\",\"vehiculeName\":\"CMA VESSEL\",\"referenceType\":\"IMO\",\"reference\":\"9123456\"},\"voyage\":{\"voyageReference\":\"001W\",\"service\":{\"code\":\"SERVICE1\"}}}" +
                "}]" +
                "}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = cmaScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        // Verify carrier information
        assertEquals("CMDU", schedule.getScac());
        
        // Verify vessel information
        assertEquals("CMA VESSEL", schedule.getVesselName());
        assertEquals("001W", schedule.getVoyageNumber());
        assertEquals("9123456", schedule.getImoNumber());
        assertEquals("SERVICE1", schedule.getServiceName());
        
        // Verify origin information
        assertEquals("USNYC", schedule.getOriginUnloc());
        assertEquals("NY Terminal", schedule.getOriginTerminal());
        assertNotNull(schedule.getOriginDepartureDate());
        
        // Verify destination information
        assertEquals("GBLON", schedule.getDestinationUnloc());
        assertEquals("London Terminal", schedule.getDestinationTerminal());
        assertNotNull(schedule.getDestinationArrivalDate());
        
        // Verify schedule type
        assertEquals("direct", schedule.getScheduleType());
        
        // Verify cutoff dates
        assertNotNull(schedule.getTerminalCutoff());
        assertNotNull(schedule.getBkCutoff());
        assertNotNull(schedule.getVgmCutoff());
        assertNotNull(schedule.getSiCutoff());
        
        // Verify enrichment service was called
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithTransshipmentSchedule() {
        String jsonResponse = "[{" +
                "\"shippingCompany\":\"0002\"," +
                "\"routingDetails\":[" +
                "{" +
                "\"pointFrom\":{\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"USNYC\"}]},\"departureDateLocal\":\"2024-01-15T10:00:00+00:00\"}," +
                "\"pointTo\":{\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"SGSIN\"}]},\"arrivalDateLocal\":\"2024-01-20T14:00:00+00:00\"}," +
                "\"transportation\":{\"meanOfTransport\":\"Vessel\",\"vehicule\":{\"vehiculeType\":\"Vessel\",\"vehiculeName\":\"VESSEL1\",\"referenceType\":\"IMO\",\"reference\":\"9111111\"},\"voyage\":{\"voyageReference\":\"V001\",\"service\":{\"code\":\"SVC1\"}}}" +
                "}," +
                "{" +
                "\"pointFrom\":{\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"SGSIN\"}]},\"departureDateLocal\":\"2024-01-22T08:00:00+00:00\"}," +
                "\"pointTo\":{\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"GBLON\"}]},\"arrivalDateLocal\":\"2024-01-28T16:00:00+00:00\"}," +
                "\"transportation\":{\"meanOfTransport\":\"Vessel\",\"vehicule\":{\"vehiculeType\":\"Vessel\",\"vehiculeName\":\"VESSEL2\",\"referenceType\":\"IMO\",\"reference\":\"9222222\"},\"voyage\":{\"voyageReference\":\"V002\",\"service\":{\"code\":\"SVC2\"}}}" +
                "}" +
                "]" +
                "}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = cmaScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        // Verify carrier information
        assertEquals("ANNU", schedule.getScac());
        
        // Verify vessel information from first liner leg
        assertEquals("VESSEL1", schedule.getVesselName());
        assertEquals("V001", schedule.getVoyageNumber());
        assertEquals("SVC1", schedule.getServiceName());
        
        // Verify origin and destination
        assertEquals("USNYC", schedule.getOriginUnloc());
        assertEquals("GBLON", schedule.getDestinationUnloc());
        
        // Verify schedule type
        assertEquals("transshipment", schedule.getScheduleType());
        
        // Verify legs
        assertNotNull(schedule.getLegs());
        assertEquals(2, schedule.getLegs().size());
        
        // Verify first leg
        InttraLeg firstLeg = schedule.getLegs().get(0);
        assertEquals(1, firstLeg.getSequence().intValue());
        assertEquals("USNYC", firstLeg.getDepartureUnloc());
        assertEquals("SGSIN", firstLeg.getArrivalUnloc());
        assertFalse(firstLeg.getTransshipmentIndicator());
        
        // Verify second leg
        InttraLeg secondLeg = schedule.getLegs().get(1);
        assertEquals(2, secondLeg.getSequence().intValue());
        assertEquals("SGSIN", secondLeg.getDepartureUnloc());
        assertEquals("GBLON", secondLeg.getArrivalUnloc());
        assertTrue(secondLeg.getTransshipmentIndicator());
        
        // Verify enrichment service was called
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithEmptyResponse() {
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse("[]");
        
        Set<InttraSchedule> schedules = cmaScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        
        // Verify enrichment service was not called
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithNullResponse() {
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse("null");
        
        Set<InttraSchedule> schedules = cmaScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        
        // Verify enrichment service was not called
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithNonVesselTransportation() {
        String jsonResponse = "[{" +
                "\"shippingCompany\":\"0011\"," +
                "\"routingDetails\":[{" +
                "\"pointFrom\":{\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"USNYC\"}]},\"departureDateLocal\":\"2024-01-15T10:00:00+00:00\"}," +
                "\"pointTo\":{\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"USCHI\"}]},\"arrivalDateLocal\":\"2024-01-16T14:00:00+00:00\"}," +
                "\"transportation\":{\"meanOfTransport\":\"Rail\"}" +
                "}]" +
                "}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = cmaScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("CHNL", schedule.getScac());
        assertNull(schedule.getServiceName()); // No service for non-vessel transport
        assertNull(schedule.getVesselName()); // No vessel info
        
        // Verify enrichment service was called
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMissingCutoffDates() {
        String jsonResponse = "[{" +
                "\"shippingCompany\":\"0015\"," +
                "\"routingDetails\":[{" +
                "\"pointFrom\":{" +
                "\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"USNYC\"}]}," +
                "\"departureDateLocal\":\"2024-01-15T10:00:00+00:00\"," +
                "\"cutOff\":null" +
                "}," +
                "\"pointTo\":{\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"GBLON\"}]},\"arrivalDateLocal\":\"2024-01-25T14:30:00+00:00\"}," +
                "\"transportation\":{\"meanOfTransport\":\"Vessel\",\"vehicule\":{\"vehiculeType\":\"Vessel\",\"vehiculeName\":\"VESSEL\",\"referenceType\":\"IMO\",\"reference\":\"9123456\"},\"voyage\":{\"voyageReference\":\"001W\"}}" +
                "}]" +
                "}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = cmaScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        // Verify null cutoff dates when not provided
        assertNull(schedule.getTerminalCutoff());
        assertNull(schedule.getBkCutoff());
        assertNull(schedule.getVgmCutoff());
        assertNull(schedule.getSiCutoff());
    }

    @Test
    public void testCreateInttraSchedules_WithInternalCodeFallback() {
        String jsonResponse = "[{" +
                "\"shippingCompany\":\"0001\"," +
                "\"routingDetails\":[{" +
                "\"pointFrom\":{\"location\":{\"internalCode\":\"NYC123\"},\"departureDateLocal\":\"2024-01-15T10:00:00+00:00\"}," +
                "\"pointTo\":{\"location\":{\"internalCode\":\"LON456\"},\"arrivalDateLocal\":\"2024-01-25T14:30:00+00:00\"}," +
                "\"transportation\":{\"meanOfTransport\":\"Vessel\",\"vehicule\":{\"vehiculeType\":\"Vessel\",\"vehiculeName\":\"VESSEL\",\"referenceType\":\"IMO\",\"reference\":\"9123456\"},\"voyage\":{\"voyageReference\":\"001W\"}}" +
                "}]" +
                "}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = cmaScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        // Verify internal code fallback when UnLoc is not available
        assertEquals("NYC123", schedule.getOriginUnloc());
        assertEquals("LON456", schedule.getDestinationUnloc());
    }

    @Test
    public void testCreateInttraSchedules_WithInvalidDateFormat() {
        String jsonResponse = "[{" +
                "\"shippingCompany\":\"0001\"," +
                "\"routingDetails\":[{" +
                "\"pointFrom\":{\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"USNYC\"}]},\"departureDateLocal\":\"invalid-date\"}," +
                "\"pointTo\":{\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"GBLON\"}]},\"arrivalDateLocal\":\"2024-01-25T14:30:00+00:00\"}," +
                "\"transportation\":{\"meanOfTransport\":\"Vessel\",\"vehicule\":{\"vehiculeType\":\"Vessel\",\"vehiculeName\":\"VESSEL\",\"referenceType\":\"IMO\",\"reference\":\"9123456\"},\"voyage\":{\"voyageReference\":\"001W\"}}" +
                "}]" +
                "}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = cmaScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        // Verify null date when parsing fails
        assertNull(schedule.getOriginDepartureDate());
        assertNotNull(schedule.getDestinationArrivalDate());
    }

    @Test
    public void testCreateInttraSchedules_WithMultipleSchedules() {
        String jsonResponse = "[" +
                "{\"shippingCompany\":\"0001\",\"routingDetails\":[{\"pointFrom\":{\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"USNYC\"}]},\"departureDateLocal\":\"2024-01-15T10:00:00+00:00\"},\"pointTo\":{\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"GBLON\"}]},\"arrivalDateLocal\":\"2024-01-25T14:30:00+00:00\"},\"transportation\":{\"meanOfTransport\":\"Vessel\",\"vehicule\":{\"vehiculeType\":\"Vessel\",\"vehiculeName\":\"VESSEL1\",\"referenceType\":\"IMO\",\"reference\":\"9111111\"},\"voyage\":{\"voyageReference\":\"001W\"}}}]}," +
                "{\"shippingCompany\":\"0002\",\"routingDetails\":[{\"pointFrom\":{\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"USNYC\"}]},\"departureDateLocal\":\"2024-01-16T10:00:00+00:00\"},\"pointTo\":{\"location\":{\"locationCodifications\":[{\"codificationType\":\"UN/Locode\",\"codification\":\"GBLON\"}]},\"arrivalDateLocal\":\"2024-01-26T14:30:00+00:00\"},\"transportation\":{\"meanOfTransport\":\"Vessel\",\"vehicule\":{\"vehiculeType\":\"Vessel\",\"vehiculeName\":\"VESSEL2\",\"referenceType\":\"IMO\",\"reference\":\"9222222\"},\"voyage\":{\"voyageReference\":\"002W\"}}}]}" +
                "]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = cmaScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(2, schedules.size());
        
        // Verify enrichment service was called twice
        verify(enrichmentService, times(2)).enrichInttraSchedule(any(InttraSchedule.class));
    }
}
