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

public class MarfretScheduleMapperTest {

    @Mock
    private CarrierConfig marfretCarrierConfig;

    @Mock
    private EnrichmentService enrichmentService;

    private MarfretScheduleMapper marfretScheduleMapper;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(marfretCarrierConfig.getScacs()).thenReturn(Collections.singletonList("MFUS"));
        doNothing().when(enrichmentService).enrichInttraSchedule(any(InttraSchedule.class));
        marfretScheduleMapper = new MarfretScheduleMapper(null, null, marfretCarrierConfig, enrichmentService);
    }

    @Test
    public void testGetScacCodes() {
        List<String> scacs = marfretScheduleMapper.getScacCodes();
        
        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertEquals("MFUS", scacs.get(0));
    }

    @Test
    public void testCreateInttraSchedules_WithValidResponse() {
        String jsonResponse = "[{" +
                "\"vesselName\":\"MARFRET VESSEL\"," +
                "\"voyageNumber\":\"001W\"," +
                "\"serviceName\":\"SERVICE1\"," +
                "\"scac\":\"MFUS\"," +
                "\"originUnloc\":\"USNYC\"," +
                "\"destinationUnloc\":\"FRPAR\"," +
                "\"originDepartureDate\":\"2024-01-15 10:00:00\"," +
                "\"destinationArrivalDate\":\"2024-01-25 14:30:00\"," +
                "\"imoNumber\":\"9123456\"," +
                "\"terminalCutoff\":\"2024-01-14 16:00:00\"," +
                "\"bkCutoff\":\"2024-01-14 12:00:00\"" +
                "}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = marfretScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("MFUS", schedule.getScac());
        assertEquals("MARFRET VESSEL", schedule.getVesselName());
        assertEquals("001W", schedule.getVoyageNumber());
        assertEquals("9123456", schedule.getImoNumber());
        assertEquals("SERVICE1", schedule.getServiceName());
        assertEquals("USNYC", schedule.getOriginUnloc());
        assertEquals("FRPAR", schedule.getDestinationUnloc());
        assertNotNull(schedule.getOriginDepartureDate());
        assertNotNull(schedule.getDestinationArrivalDate());
        assertNotNull(schedule.getTerminalCutoff());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithEmptyResponse() {
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse("[]");
        
        Set<InttraSchedule> schedules = marfretScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithNullResponse() {
        String jsonResponse = "[]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = marfretScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMissingCutoffDate() {
        String jsonResponse = "[{" +
                "\"vesselName\":\"MARFRET VESSEL\"," +
                "\"voyageNumber\":\"001W\"," +
                "\"service\":\"SERVICE1\"," +
                "\"departurePort\":\"USNYC\"," +
                "\"arrivalPort\":\"FRPAR\"," +
                "\"departureDate\":\"2024-01-15 10:00:00\"," +
                "\"arrivalDate\":\"2024-01-25 14:30:00\"," +
                "\"imoNumber\":\"9123456\"" +
                "}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = marfretScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        assertNull(schedule.getTerminalCutoff());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }
}
