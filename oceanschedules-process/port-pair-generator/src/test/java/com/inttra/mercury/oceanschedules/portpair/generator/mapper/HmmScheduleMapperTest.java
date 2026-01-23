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

public class HmmScheduleMapperTest {

    @Mock
    private CarrierConfig hmmCarrierConfig;

    @Mock
    private EnrichmentService enrichmentService;

    private HmmScheduleMapper hmmScheduleMapper;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(hmmCarrierConfig.getScacs()).thenReturn(Collections.singletonList("HDMU"));
        doNothing().when(enrichmentService).enrichInttraSchedule(any(InttraSchedule.class));
        hmmScheduleMapper = new HmmScheduleMapper(null, null, hmmCarrierConfig, enrichmentService);
    }

    @Test
    public void testGetScacCodes() {
        List<String> scacs = hmmScheduleMapper.getScacCodes();
        
        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertEquals("HDMU", scacs.get(0));
    }

    @Test
    public void testCreateInttraSchedules_WithValidResponse() {
        String jsonResponse = "{\"resultData\":[{" +
                "\"cargoCutOffTime\":\"2024-01-14T16:00:00\"," +
                "\"docuCutOffTime\":\"2024-01-14T12:00:00\"," +
                "\"vessel\":[{\"loadPort\":\"NEW YORK\",\"loadPortCode\":\"USNYC\",\"dischargePort\":\"LONDON\",\"dischargePortCode\":\"GBLON\",\"vesselDepartureDate\":\"2024-01-15T10:00:00\",\"vesselArrivalDate\":\"2024-01-25T14:30:00\",\"vesselName\":\"HMM VESSEL\",\"voyageNumber\":\"001W\",\"vesselLoop\":\"SERVICE1\",\"lloydRegisterNo\":\"9123456\"}]" +
                "}]}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = hmmScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("HDMU", schedule.getScac());
        assertEquals("HMM VESSEL", schedule.getVesselName());
        assertEquals("001W", schedule.getVoyageNumber());
        assertEquals("9123456", schedule.getImoNumber());
        assertEquals("SERVICE1", schedule.getServiceName());
        assertEquals("USNYC", schedule.getOriginUnloc());
        assertEquals("GBLON", schedule.getDestinationUnloc());
        assertNotNull(schedule.getOriginDepartureDate());
        assertNotNull(schedule.getDestinationArrivalDate());
        assertNotNull(schedule.getTerminalCutoff());
        assertNotNull(schedule.getSiCutoff());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithEmptyResponse() {
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse("{\"resultData\":[]}");
        
        Set<InttraSchedule> schedules = hmmScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithInlands() {
        String jsonResponse = "{\"resultData\":[{" +
                "\"cargoCutOffTime\":\"2024-01-14T16:00:00\"," +
                "\"docuCutOffTime\":\"2024-01-14T12:00:00\"," +
                "\"vessel\":[{\"loadPort\":\"NEW YORK\",\"loadPortCode\":\"USNYC\",\"dischargePort\":\"SOUTHAMPTON\",\"dischargePortCode\":\"GBSOU\",\"vesselDepartureDate\":\"2024-01-15T10:00:00\",\"vesselArrivalDate\":\"2024-01-25T14:30:00\",\"vesselName\":\"VESSEL\",\"voyageNumber\":\"001W\",\"vesselLoop\":\"SVC1\",\"lloydRegisterNo\":\"9123456\"}]," +
                "\"inboundInland\":{\"fromUnLocationCode\":\"GBSOU\",\"toUnLocationCode\":\"DEKLN\",\"fromLocationDepatureDate\":\"2024-01-26T08:00:00\",\"toLocationArrivalDate\":\"2024-01-26T14:00:00\",\"transMode\":\"RAIL\"}" +
                "}]}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = hmmScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertNotNull(schedule.getLegs());
        assertEquals(2, schedule.getLegs().size()); // 1 vessel + 1 inland
        
        // Verify vessel leg
        assertEquals("VESSEL", schedule.getVesselName());
        assertEquals("001W", schedule.getVoyageNumber());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithNullResponse() {
        String jsonResponse = "{\"vessel\":[]}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = hmmScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMissingVesselName() {
        String jsonResponse = "{\"resultData\":[{" +
                "\"vessel\":[{\"loadPort\":\"NEW YORK\",\"loadPortCode\":\"USNYC\",\"dischargePort\":\"LONDON\",\"dischargePortCode\":\"GBLON\",\"vesselDepartureDate\":\"2024-01-15T10:00:00\",\"vesselArrivalDate\":\"2024-01-25T14:30:00\",\"voyageNumber\":\"001W\",\"vesselLoop\":\"SERVICE1\"}]" +
                "}]}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = hmmScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        assertEquals("TBD", schedule.getVesselName());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMissingCutoffDates() {
        String jsonResponse = "{\"resultData\":[{" +
                "\"vessel\":[{\"loadPort\":\"NEW YORK\",\"loadPortCode\":\"USNYC\",\"dischargePort\":\"LONDON\",\"dischargePortCode\":\"GBLON\",\"vesselDepartureDate\":\"2024-01-15T10:00:00\",\"vesselArrivalDate\":\"2024-01-25T14:30:00\",\"vesselName\":\"HMM VESSEL\",\"voyageNumber\":\"001W\",\"vesselLoop\":\"SERVICE1\",\"lloydRegisterNo\":\"9123456\"}]" +
                "}]}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = hmmScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        assertNull(schedule.getTerminalCutoff());
        assertNull(schedule.getSiCutoff());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }
}
