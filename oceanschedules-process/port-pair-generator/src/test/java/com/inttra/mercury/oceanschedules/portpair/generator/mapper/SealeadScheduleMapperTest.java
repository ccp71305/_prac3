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

public class SealeadScheduleMapperTest {

    @Mock
    private CarrierConfig sealeadCarrierConfig;

    @Mock
    private EnrichmentService enrichmentService;

    private SealeadScheduleMapper sealeadScheduleMapper;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(sealeadCarrierConfig.getScacs()).thenReturn(Collections.singletonList("SJHH"));
        doNothing().when(enrichmentService).enrichInttraSchedule(any(InttraSchedule.class));
        sealeadScheduleMapper = new SealeadScheduleMapper(null, null, sealeadCarrierConfig, enrichmentService);
    }

    @Test
    public void testGetScacCodes() {
        List<String> scacs = sealeadScheduleMapper.getScacCodes();
        
        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertEquals("SJHH", scacs.get(0));
    }

    @Test
    public void testCreateInttraSchedules_WithDirectSchedule() {
        String jsonResponse = "{\"d\":{\"results\":[{" +
                "\"Vesselname\":\"SEALEAD VESSEL\"," +
                "\"Imonumber\":\"9123456\"," +
                "\"Voyagenumber\":\"001\"," +
                "\"Servicename\":\"SERVICE1\"," +
                "\"Originunloc\":\"USNYC\"," +
                "\"Destinationunloc\":\"GBLON\"," +
                "\"Origindeparturedate\":\"20240115100000\"," +
                "\"Destinationarrivaldate\":\"20240125143000\"," +
                "\"Bkcutoff\":\"20240114160000\"," +
                "\"Sicutoff\":\"20240114120000\"," +
                "\"Vgmcutoff\":\"20240114150000\"," +
                "\"Hazbkcutoff\":\"20240114140000\"," +
                "\"Reefercutoff\":\"20240114130000\"," +
                "\"Estimatedterminalcutoff\":\"20240114110000\"," +
                "\"Terminalcutoff\":\"20240114100000\"" +
                "}]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = sealeadScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("SJHH", schedule.getScac());
        assertEquals("SEALEAD VESSEL", schedule.getVesselName());
        assertEquals("001", schedule.getVoyageNumber());
        assertEquals("9123456", schedule.getImoNumber());
        assertEquals("SERVICE1", schedule.getServiceName());
        assertEquals("USNYC", schedule.getOriginUnloc());
        assertEquals("GBLON", schedule.getDestinationUnloc());
        assertNotNull(schedule.getOriginDepartureDate());
        assertNotNull(schedule.getDestinationArrivalDate());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithTransshipmentSchedule() {
        String jsonResponse = "{\"d\":{\"results\":[{" +
                "\"Vesselname\":\"SEALEAD VESSEL\"," +
                "\"Imonumber\":\"9123456\"," +
                "\"Voyagenumber\":\"001\"," +
                "\"Servicename\":\"SERVICE1\"," +
                "\"Originunloc\":\"USNYC\"," +
                "\"Destinationunloc\":\"GBLON\"," +
                "\"Origindeparturedate\":\"20240115100000\"," +
                "\"Destinationarrivaldate\":\"20240126163000\"," +
                "\"ScheduleToLeg\":{\"results\":[" +
                "{\"Vesselname\":\"SEALEAD VESSEL\",\"Imonumber\":\"9123456\",\"Voyagenumber\":\"001\",\"Servicename\":\"SERVICE1\",\"Departureunloc\":\"USNYC\",\"Arrivalunloc\":\"NLRTM\",\"Departuredate\":\"20240115100000\",\"Arrivaldate\":\"20240120143000\"}," +
                "{\"Vesselname\":\"SEALEAD FEEDER\",\"Imonumber\":\"9234567\",\"Voyagenumber\":\"002\",\"Servicename\":\"SERVICE1\",\"Departureunloc\":\"NLRTM\",\"Arrivalunloc\":\"GBLON\",\"Departuredate\":\"20240122080000\",\"Arrivaldate\":\"20240126163000\"}" +
                "]}" +
                "}]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = sealeadScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("SJHH", schedule.getScac());
        assertEquals(2, schedule.getLegs().size());
        assertEquals("GBLON", schedule.getDestinationUnloc());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithAllCutoffDates() {
        String jsonResponse = "{\"d\":{\"results\":[{" +
                "\"Vesselname\":\"SEALEAD VESSEL\"," +
                "\"Imonumber\":\"9123456\"," +
                "\"Voyagenumber\":\"001\"," +
                "\"Servicename\":\"SERVICE1\"," +
                "\"Originunloc\":\"USNYC\"," +
                "\"Destinationunloc\":\"GBLON\"," +
                "\"Origindeparturedate\":\"20240115100000\"," +
                "\"Destinationarrivaldate\":\"20240125143000\"," +
                "\"Bkcutoff\":\"20240114160000\"," +
                "\"Sicutoff\":\"20240114120000\"," +
                "\"Vgmcutoff\":\"20240114150000\"," +
                "\"Hazbkcutoff\":\"20240114140000\"," +
                "\"Reefercutoff\":\"20240114130000\"," +
                "\"Estimatedterminalcutoff\":\"20240114110000\"," +
                "\"Terminalcutoff\":\"20240114100000\"" +
                "}]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = sealeadScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertNotNull(schedule.getTerminalCutoff());
        assertNotNull(schedule.getSiCutoff());
        assertNotNull(schedule.getVgmCutoff());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithEmptyResponse() {
        String jsonResponse = "{\"d\":{\"results\":[]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = sealeadScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithNullResponse() {
        String jsonResponse = "{\"d\":{\"results\":[]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = sealeadScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMissingCutoffDates() {
        String jsonResponse = "{\"d\":{\"results\":[{" +
                "\"Vesselname\":\"SEALEAD VESSEL\"," +
                "\"Imonumber\":\"9123456\"," +
                "\"Voyagenumber\":\"001\"," +
                "\"Servicename\":\"SERVICE1\"," +
                "\"Originunloc\":\"USNYC\"," +
                "\"Destinationunloc\":\"GBLON\"," +
                "\"Origindeparturedate\":\"20240115100000\"," +
                "\"Destinationarrivaldate\":\"20240125143000\"" +
                "}]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = sealeadScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("SEALEAD VESSEL", schedule.getVesselName());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMissingIMO() {
        String jsonResponse = "{\"d\":{\"results\":[{" +
                "\"Vesselname\":\"SEALEAD VESSEL\"," +
                "\"Voyagenumber\":\"001\"," +
                "\"Servicename\":\"SERVICE1\"," +
                "\"Originunloc\":\"USNYC\"," +
                "\"Destinationunloc\":\"GBLON\"," +
                "\"Origindeparturedate\":\"20240115100000\"," +
                "\"Destinationarrivaldate\":\"20240125143000\"" +
                "}]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = sealeadScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("SEALEAD VESSEL", schedule.getVesselName());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMultipleSchedules() {
        String jsonResponse = "{\"d\":{\"results\":[" +
                "{\"Vesselname\":\"VESSEL1\",\"Imonumber\":\"9111111\",\"Voyagenumber\":\"001\",\"Servicename\":\"SERVICE1\",\"Originunloc\":\"USNYC\",\"Destinationunloc\":\"GBLON\",\"Origindeparturedate\":\"20240115100000\",\"Destinationarrivaldate\":\"20240125143000\"}," +
                "{\"Vesselname\":\"VESSEL2\",\"Imonumber\":\"9222222\",\"Voyagenumber\":\"002\",\"Servicename\":\"SERVICE2\",\"Originunloc\":\"USNYC\",\"Destinationunloc\":\"DEKLN\",\"Origindeparturedate\":\"20240116100000\",\"Destinationarrivaldate\":\"20240126143000\"}" +
                "]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = sealeadScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(2, schedules.size());
        
        verify(enrichmentService, times(2)).enrichInttraSchedule(any(InttraSchedule.class));
    }
}
