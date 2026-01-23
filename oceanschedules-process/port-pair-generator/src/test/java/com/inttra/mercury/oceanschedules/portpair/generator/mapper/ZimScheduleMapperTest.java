package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.service.EnrichmentService;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ZimScheduleMapperTest {

    @Mock
    private CarrierConfig zimCarrierConfig;

    @Mock
    private EnrichmentService enrichmentService;

    private ZimScheduleMapper zimScheduleMapper;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(zimCarrierConfig.getScacs()).thenReturn(Collections.singletonList("ZIMU"));
        doNothing().when(enrichmentService).enrichInttraSchedule(any(InttraSchedule.class));
        zimScheduleMapper = new ZimScheduleMapper(null, null, zimCarrierConfig, enrichmentService);
    }

    @Test
    public void testGetScacCodes() {
        List<String> scacs = zimScheduleMapper.getScacCodes();
        
        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertEquals("ZIMU", scacs.get(0));
    }

    @Test
    public void testCreateInttraSchedules_WithValidSchedule() {
        String jsonResponse = "{\"response\":{\"routes\":[{" +
                "\"routeLegs\":[{" +
                "\"vesselName\":\"ZIM VESSEL\"," +
                "\"lloydsCode\":\"9123456\"," +
                "\"voyage\":\"001\"," +
                "\"leg\":\"002\"," +
                "\"line\":\"SERVICE1\"," +
                "\"departurePort\":\"USNYC\"," +
                "\"arrivalPort\":\"GBLON\"," +
                "\"departureDate\":\"2024-01-15T10:00:00+00:00\"," +
                "\"arrivalDate\":\"2024-01-25T14:30:00+00:00\"," +
                "\"containerClosingDate\":\"2024-01-14T16:00:00+00:00\"," +
                "\"docClosingDate\":\"2024-01-14T12:00:00+00:00\"," +
                "\"vgmClosingDate\":\"2024-01-14T15:00:00+00:00\"" +
                "}]" +
                "}]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = zimScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("ZIMU", schedule.getScac());
        assertEquals("ZIM VESSEL", schedule.getVesselName());
        assertEquals("001002", schedule.getVoyageNumber());
        assertEquals("9123456", schedule.getImoNumber());
        assertEquals("SERVICE1", schedule.getServiceName());
        assertEquals("USNYC", schedule.getOriginUnloc());
        assertEquals("GBLON", schedule.getDestinationUnloc());
        assertNotNull(schedule.getOriginDepartureDate());
        assertNotNull(schedule.getDestinationArrivalDate());
        assertNotNull(schedule.getTerminalCutoff());
        assertNotNull(schedule.getSiCutoff());
        assertNotNull(schedule.getVgmCutoff());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMultipleLegs() {
        String jsonResponse = "{\"response\":{\"routes\":[{" +
                "\"routeLegs\":[" +
                "{\"vesselName\":\"VESSEL1\",\"lloydsCode\":\"9111111\",\"voyage\":\"001\",\"leg\":\"002\",\"line\":\"SERVICE1\",\"departurePort\":\"USNYC\",\"arrivalPort\":\"GBLON\",\"departureDate\":\"2024-01-15T10:00:00+00:00\",\"arrivalDate\":\"2024-01-20T14:30:00+00:00\"}," +
                "{\"vesselName\":\"VESSEL2\",\"lloydsCode\":\"9222222\",\"voyage\":\"003\",\"leg\":\"004\",\"line\":\"SERVICE2\",\"departurePort\":\"GBLON\",\"arrivalPort\":\"DEKLN\",\"departureDate\":\"2024-01-22T08:00:00+00:00\",\"arrivalDate\":\"2024-01-26T16:00:00+00:00\"}" +
                "]" +
                "}]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = zimScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("ZIMU", schedule.getScac());
        assertEquals(2, schedule.getLegs().size());
        assertEquals("VESSEL1", schedule.getVesselName());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithLandTransport() {
        String jsonResponse = "{\"response\":{\"routes\":[{" +
                "\"routeLegs\":[" +
                "{\"vesselName\":\"Land Trans\",\"departurePort\":\"USCHI\",\"arrivalPort\":\"USNYC\",\"departureDate\":\"2024-01-14T08:00:00+00:00\",\"arrivalDate\":\"2024-01-14T14:00:00+00:00\"}," +
                "{\"vesselName\":\"ZIM VESSEL\",\"lloydsCode\":\"9123456\",\"voyage\":\"001\",\"leg\":\"002\",\"line\":\"SERVICE1\",\"departurePort\":\"USNYC\",\"arrivalPort\":\"GBLON\",\"departureDate\":\"2024-01-15T10:00:00+00:00\",\"arrivalDate\":\"2024-01-25T14:30:00+00:00\"}" +
                "]" +
                "}]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = zimScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("ZIMU", schedule.getScac());
        assertEquals("ZIM VESSEL", schedule.getVesselName());
        assertEquals(2, schedule.getLegs().size());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithEmptyResponse() {
        String jsonResponse = "{\"response\":{\"routes\":[]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = zimScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithNullRoutes() {
        String jsonResponse = "{\"response\":{\"routes\":[]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = zimScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMissingCutoffDates() {
        String jsonResponse = "{\"response\":{\"routes\":[{" +
                "\"routeLegs\":[{" +
                "\"vesselName\":\"ZIM VESSEL\"," +
                "\"lloydsCode\":\"9123456\"," +
                "\"voyage\":\"001\"," +
                "\"leg\":\"002\"," +
                "\"line\":\"SERVICE1\"," +
                "\"departurePort\":\"USNYC\"," +
                "\"arrivalPort\":\"GBLON\"," +
                "\"departureDate\":\"2024-01-15T10:00:00+00:00\"," +
                "\"arrivalDate\":\"2024-01-25T14:30:00+00:00\"" +
                "}]" +
                "}]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = zimScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertNull(schedule.getTerminalCutoff());
        assertNull(schedule.getSiCutoff());
        assertNull(schedule.getVgmCutoff());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithSingleVoyageNumber() {
        String jsonResponse = "{\"response\":{\"routes\":[{" +
                "\"routeLegs\":[{" +
                "\"vesselName\":\"ZIM VESSEL\"," +
                "\"lloydsCode\":\"9123456\"," +
                "\"voyage\":\"001\"," +
                "\"line\":\"SERVICE1\"," +
                "\"departurePort\":\"USNYC\"," +
                "\"arrivalPort\":\"GBLON\"," +
                "\"departureDate\":\"2024-01-15T10:00:00+00:00\"," +
                "\"arrivalDate\":\"2024-01-25T14:30:00+00:00\"" +
                "}]" +
                "}]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = zimScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        assertEquals("001", schedule.getVoyageNumber());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithNonUSCountry() {
        String jsonResponse = "{\"response\":{\"routes\":[{" +
                "\"routeLegs\":[{" +
                "\"vesselName\":\"ZIM VESSEL\"," +
                "\"lloydsCode\":\"9123456\"," +
                "\"voyage\":\"001\"," +
                "\"leg\":\"002\"," +
                "\"line\":\"SERVICE1\"," +
                "\"departurePort\":\"NLRTM\"," +
                "\"arrivalPort\":\"GBLON\"," +
                "\"departureDate\":\"2024-01-15T10:00:00+00:00\"," +
                "\"arrivalDate\":\"2024-01-25T14:30:00+00:00\"," +
                "\"containerClosingDate\":\"2024-01-14T16:00:00+00:00\"," +
                "\"docClosingDate\":\"2024-01-14T12:00:00+00:00\"," +
                "\"usDocClosingDate\":\"2024-01-14T10:00:00+00:00\"" +
                "}]" +
                "}]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = zimScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertNotNull(schedule.getSiCutoff());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }
}
