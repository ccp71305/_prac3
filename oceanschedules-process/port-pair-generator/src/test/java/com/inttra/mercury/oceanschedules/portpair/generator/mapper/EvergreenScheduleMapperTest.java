package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.service.EnrichmentService;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.APIClient;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class EvergreenScheduleMapperTest {

    private EvergreenScheduleMapper evergreenScheduleMapper;
    private EnrichmentService enrichmentService;
    private CarrierConfig evergreenCarrierConfig;

    @BeforeEach
    public void setUp() {
        PortPairGeneratorConfig config = mock(PortPairGeneratorConfig.class);
        APIClient apiClient = mock(APIClient.class);
        enrichmentService = mock(EnrichmentService.class);
        
        evergreenCarrierConfig = new CarrierConfig();
        evergreenCarrierConfig.setName("evergreen");
        evergreenCarrierConfig.setScacs(Arrays.asList("EGLV"));
        
        evergreenScheduleMapper = new EvergreenScheduleMapper(config, apiClient, evergreenCarrierConfig, enrichmentService);
        
        doNothing().when(enrichmentService).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testGetScacCodes() {
        List<String> scacs = evergreenScheduleMapper.getScacCodes();
        
        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertEquals("EGLV", scacs.get(0));
    }

    @Test
    public void testCreateInttraSchedules_WithValidResponse() {
        String jsonResponse = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2024-01-15T10:00:00-05:00\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"GBLON\"},\"dateTime\":\"2024-01-25T14:30:00+00:00\"}," +
                "\"legs\":[{" +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2024-01-15T10:00:00-05:00\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"GBLON\"},\"dateTime\":\"2024-01-25T14:30:00+00:00\"}," +
                "\"transport\":{\"modeOfTransport\":\"VESSEL\",\"vessel\":{\"name\":\"EVERGREEN VESSEL\"},\"servicePartners\":[{\"carrierServiceCode\":\"SERVICE1\",\"carrierExportVoyageNumber\":\"001E\"}]}" +
                "}]," +
                "\"cutOffTimes\":[" +
                "{\"cutOffDateTimeCode\":\"FCO\",\"cutOffDateTime\":\"2024-01-14T16:00:00-05:00\"}," +
                "{\"cutOffDateTimeCode\":\"VCO\",\"cutOffDateTime\":\"2024-01-14T14:00:00-05:00\"}" +
                "]" +
                "}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = evergreenScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("EGLV", schedule.getScac());
        assertEquals("EVERGREEN VESSEL", schedule.getVesselName());
        assertEquals("001E", schedule.getVoyageNumber());
        assertEquals("SERVICE1", schedule.getServiceName());
        assertEquals("9999999", schedule.getImoNumber()); // Default IMO number
        assertEquals("USNYC", schedule.getOriginUnloc());
        assertEquals("GBLON", schedule.getDestinationUnloc());
        assertNotNull(schedule.getOriginDepartureDate());
        assertNotNull(schedule.getDestinationArrivalDate());
        assertNotNull(schedule.getTerminalCutoff());
        assertNotNull(schedule.getVgmCutoff());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithEmptyResponse() {
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse("[]");
        
        Set<InttraSchedule> schedules = evergreenScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithNullLegs() {
        String jsonResponse = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2024-01-15T10:00:00-05:00\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"GBLON\"},\"dateTime\":\"2024-01-25T14:30:00+00:00\"}," +
                "\"legs\":null" +
                "}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = evergreenScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithNonVesselTransport() {
        String jsonResponse = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2024-01-15T10:00:00-05:00\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"GBLON\"},\"dateTime\":\"2024-01-25T14:30:00+00:00\"}," +
                "\"legs\":[{" +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2024-01-15T10:00:00-05:00\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"GBLON\"},\"dateTime\":\"2024-01-25T14:30:00+00:00\"}," +
                "\"transport\":{\"modeOfTransport\":\"RAIL\",\"servicePartners\":[{\"carrierServiceCode\":\"RAIL1\",\"carrierExportVoyageNumber\":\"R001\"}]}" +
                "}]" +
                "}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = evergreenScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertNull(schedule.getVesselName()); // No liner leg
        assertNull(schedule.getVoyageNumber());
        assertNull(schedule.getServiceName());
    }

    @Test
    public void testCreateInttraSchedules_WithDateOnlyFormat() {
        String jsonResponse = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2024-01-15\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"GBLON\"},\"dateTime\":\"2024-01-25\"}," +
                "\"legs\":[{" +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2024-01-15\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"GBLON\"},\"dateTime\":\"2024-01-25\"}," +
                "\"transport\":{\"modeOfTransport\":\"VESSEL\",\"vessel\":{\"name\":\"VESSEL\"},\"servicePartners\":[{\"carrierServiceCode\":\"SVC1\",\"carrierExportVoyageNumber\":\"001E\"}]}" +
                "}]" +
                "}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = evergreenScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertNotNull(schedule.getOriginDepartureDate());
        assertNotNull(schedule.getDestinationArrivalDate());
        assertEquals(0, schedule.getOriginDepartureDate().getHour()); // Should be start of day
    }

    @Test
    public void testCreateInttraSchedules_WithMissingVoyageNumber() {
        String jsonResponse = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2024-01-15T10:00:00-05:00\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"GBLON\"},\"dateTime\":\"2024-01-25T14:30:00+00:00\"}," +
                "\"legs\":[{" +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2024-01-15T10:00:00-05:00\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"GBLON\"},\"dateTime\":\"2024-01-25T14:30:00+00:00\"}," +
                "\"transport\":{\"modeOfTransport\":\"VESSEL\",\"vessel\":{\"name\":\"VESSEL\"},\"servicePartners\":[{\"carrierServiceCode\":\"SVC1\"}]}" +
                "}]" +
                "}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = evergreenScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("TBD", schedule.getVoyageNumber()); // Default when missing
    }

    @Test
    public void testCreateInttraSchedules_WithTransshipment() {
        String jsonResponse = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2024-01-15T10:00:00-05:00\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"GBLON\"},\"dateTime\":\"2024-01-27T14:30:00+00:00\"}," +
                "\"legs\":[" +
                "{\"departure\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2024-01-15T10:00:00-05:00\"},\"arrival\":{\"location\":{\"UNLocationCode\":\"SGSIN\"},\"dateTime\":\"2024-01-20T14:00:00+08:00\"},\"transport\":{\"modeOfTransport\":\"VESSEL\",\"vessel\":{\"name\":\"VESSEL1\"},\"servicePartners\":[{\"carrierServiceCode\":\"SVC1\",\"carrierExportVoyageNumber\":\"001E\"}]}}," +
                "{\"departure\":{\"location\":{\"UNLocationCode\":\"SGSIN\"},\"dateTime\":\"2024-01-22T08:00:00+08:00\"},\"arrival\":{\"location\":{\"UNLocationCode\":\"GBLON\"},\"dateTime\":\"2024-01-27T14:30:00+00:00\"},\"transport\":{\"modeOfTransport\":\"VESSEL\",\"vessel\":{\"name\":\"VESSEL2\"},\"servicePartners\":[{\"carrierServiceCode\":\"SVC2\",\"carrierExportVoyageNumber\":\"002E\"}]}}" +
                "]" +
                "}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = evergreenScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertNotNull(schedule.getLegs());
        assertEquals(2, schedule.getLegs().size());
        
        assertFalse(schedule.getLegs().get(0).getTransshipmentIndicator());
        assertTrue(schedule.getLegs().get(1).getTransshipmentIndicator());
    }
}
