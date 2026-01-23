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

public class SwireScheduleMapperTest {

    @Mock
    private CarrierConfig swireCarrierConfig;

    @Mock
    private EnrichmentService enrichmentService;

    private SwireScheduleMapper swireScheduleMapper;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(swireCarrierConfig.getScacs()).thenReturn(Collections.singletonList("CHVW"));
        doNothing().when(enrichmentService).enrichInttraSchedule(any(InttraSchedule.class));
        swireScheduleMapper = new SwireScheduleMapper(null, null, swireCarrierConfig, enrichmentService);
    }

    @Test
    public void testGetScacCodes() {
        List<String> scacs = swireScheduleMapper.getScacCodes();
        
        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertEquals("CHVW", scacs.get(0));
    }

    @Test
    public void testCreateInttraSchedules_WithMainlineSchedule() {
        String jsonResponse = "{\"FUNRESPONSE\":[{" +
                "\"vessel_name\":\"SWIRE VESSEL\"," +
                "\"vessel_imo\":\"9123456\"," +
                "\"voyage_number\":\"001\"," +
                "\"bound\":\"N\"," +
                "\"service_name\":\"SERVICE1\"," +
                "\"origin\":\"USNYC\"," +
                "\"delivery\":\"GBLON\"," +
                "\"etd\":\"2024-01-15 10:00:00.0\"," +
                "\"eta\":\"2024-01-25 14:30:00.0\"," +
                "\"portpair\":[{" +
                "\"vessel_name\":\"SWIRE VESSEL\"," +
                "\"vessel_imo\":\"9123456\"," +
                "\"voyage_number\":\"001\"," +
                "\"bound\":\"N\"," +
                "\"service_name\":\"SERVICE1\"," +
                "\"pol\":\"USNYC\"," +
                "\"pod\":\"GBLON\"," +
                "\"etd\":\"2024-01-15 10:00:00.0\"," +
                "\"eta\":\"2024-01-25 14:30:00.0\"," +
                "\"schedule_type\":\"Mainline\"" +
                "}]" +
                "}]}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = swireScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("CHVW", schedule.getScac());
        assertEquals("SWIRE VESSEL", schedule.getVesselName());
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
    public void testCreateInttraSchedules_WithNonMainlineSchedule_SkipsTransport() {
        String jsonResponse = "{\"FUNRESPONSE\":[{" +
                "\"vessel_name\":\"SWIRE VESSEL\"," +
                "\"vessel_imo\":\"9123456\"," +
                "\"voyage_number\":\"001\"," +
                "\"bound\":\"N\"," +
                "\"service_name\":\"SERVICE1\"," +
                "\"origin\":\"USNYC\"," +
                "\"delivery\":\"GBLON\"," +
                "\"etd\":\"2024-01-15 10:00:00.0\"," +
                "\"eta\":\"2024-01-25 14:30:00.0\"," +
                "\"portpair\":[{" +
                "\"vessel_name\":\"FEEDER VESSEL\"," +
                "\"voyage_number\":\"001\"," +
                "\"bound\":\"N\"," +
                "\"service_name\":\"SERVICE1\"," +
                "\"pol\":\"USNYC\"," +
                "\"pod\":\"GBLON\"," +
                "\"etd\":\"2024-01-15 10:00:00.0\"," +
                "\"eta\":\"2024-01-25 14:30:00.0\"," +
                "\"schedule_type\":\"Feeder\"" +
                "}]" +
                "}]}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = swireScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(!schedules.isEmpty());
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMillisecondTimestamps() {
        String jsonResponse = "{\"FUNRESPONSE\":[{" +
                "\"vessel_name\":\"SWIRE VESSEL\"," +
                "\"vessel_imo\":\"9123456\"," +
                "\"voyage_number\":\"001\"," +
                "\"bound\":\"N\"," +
                "\"service_name\":\"SERVICE1\"," +
                "\"origin\":\"USNYC\"," +
                "\"delivery\":\"GBLON\"," +
                "\"etd\":\"2024-01-15 10:00:00.0\"," +
                "\"eta\":\"2024-01-25 14:30:00.0\"," +
                "\"portpair\":[{" +
                "\"vessel_name\":\"SWIRE VESSEL\"," +
                "\"vessel_imo\":\"9123456\"," +
                "\"voyage_number\":\"001\"," +
                "\"bound\":\"N\"," +
                "\"service_name\":\"SERVICE1\"," +
                "\"pol\":\"USNYC\"," +
                "\"pod\":\"GBLON\"," +
                "\"etd\":\"2024-01-15 10:00:00.0\"," +
                "\"eta\":\"2024-01-25 14:30:00.0\"," +
                "\"schedule_type\":\"Mainline\"" +
                "}]" +
                "}]}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = swireScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertNotNull(schedule.getOriginDepartureDate());
        assertNotNull(schedule.getDestinationArrivalDate());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithEmptyResponse() {
        String jsonResponse = "{\"FUNRESPONSE\":[]}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = swireScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithNullResponse() {
        String jsonResponse = "{\"FUNRESPONSE\":null}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = swireScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMissingCutoffDates() {
        String jsonResponse = "{\"FUNRESPONSE\":[{" +
                "\"vessel_name\":\"SWIRE VESSEL\"," +
                "\"vessel_imo\":\"9123456\"," +
                "\"voyage_number\":\"001\"," +
                "\"bound\":\"N\"," +
                "\"service_name\":\"SERVICE1\"," +
                "\"origin\":\"USNYC\"," +
                "\"delivery\":\"GBLON\"," +
                "\"etd\":\"2024-01-15 10:00:00.0\"," +
                "\"eta\":\"2024-01-25 14:30:00.0\"," +
                "\"portpair\":[{" +
                "\"vessel_name\":\"SWIRE VESSEL\"," +
                "\"vessel_imo\":\"9123456\"," +
                "\"voyage_number\":\"001\"," +
                "\"bound\":\"N\"," +
                "\"service_name\":\"SERVICE1\"," +
                "\"pol\":\"USNYC\"," +
                "\"pod\":\"GBLON\"," +
                "\"etd\":\"2024-01-15 10:00:00.0\"," +
                "\"eta\":\"2024-01-25 14:30:00.0\"," +
                "\"schedule_type\":\"Mainline\"" +
                "}]" +
                "}]}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = swireScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("SWIRE VESSEL", schedule.getVesselName());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMissingIMO() {
        String jsonResponse = "{\"FUNRESPONSE\":[{" +
                "\"vessel_name\":\"SWIRE VESSEL\"," +
                "\"voyage_number\":\"001\"," +
                "\"bound\":\"N\"," +
                "\"service_name\":\"SERVICE1\"," +
                "\"origin\":\"USNYC\"," +
                "\"delivery\":\"GBLON\"," +
                "\"etd\":\"2024-01-15 10:00:00.0\"," +
                "\"eta\":\"2024-01-25 14:30:00.0\"," +
                "\"portpair\":[{" +
                "\"vessel_name\":\"SWIRE VESSEL\"," +
                "\"voyage_number\":\"001\"," +
                "\"bound\":\"N\"," +
                "\"service_name\":\"SERVICE1\"," +
                "\"pol\":\"USNYC\"," +
                "\"pod\":\"GBLON\"," +
                "\"etd\":\"2024-01-15 10:00:00.0\"," +
                "\"eta\":\"2024-01-25 14:30:00.0\"," +
                "\"schedule_type\":\"Mainline\"" +
                "}]" +
                "}]}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = swireScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("SWIRE VESSEL", schedule.getVesselName());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMultipleSchedules() {
        String jsonResponse = "{\"FUNRESPONSE\":[" +
                "{\"vessel_name\":\"VESSEL1\",\"vessel_imo\":\"9111111\",\"voyage_number\":\"001\",\"bound\":\"N\",\"service_name\":\"SERVICE1\",\"origin\":\"USNYC\",\"delivery\":\"GBLON\",\"etd\":\"2024-01-15 10:00:00.0\",\"eta\":\"2024-01-25 14:30:00.0\",\"portpair\":[{\"vessel_name\":\"VESSEL1\",\"vessel_imo\":\"9111111\",\"voyage_number\":\"001\",\"bound\":\"N\",\"service_name\":\"SERVICE1\",\"pol\":\"USNYC\",\"pod\":\"GBLON\",\"etd\":\"2024-01-15 10:00:00.0\",\"eta\":\"2024-01-25 14:30:00.0\",\"schedule_type\":\"Mainline\"}]}," +
                "{\"vessel_name\":\"VESSEL2\",\"vessel_imo\":\"9222222\",\"voyage_number\":\"002\",\"bound\":\"S\",\"service_name\":\"SERVICE2\",\"origin\":\"USNYC\",\"delivery\":\"DEKLN\",\"etd\":\"2024-01-16 10:00:00.0\",\"eta\":\"2024-01-26 14:30:00.0\",\"portpair\":[{\"vessel_name\":\"VESSEL2\",\"vessel_imo\":\"9222222\",\"voyage_number\":\"002\",\"bound\":\"S\",\"service_name\":\"SERVICE2\",\"pol\":\"USNYC\",\"pod\":\"DEKLN\",\"etd\":\"2024-01-16 10:00:00.0\",\"eta\":\"2024-01-26 14:30:00.0\",\"schedule_type\":\"Mainline\"}]}" +
                "]}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = swireScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(2, schedules.size());
        
        verify(enrichmentService, times(2)).enrichInttraSchedule(any(InttraSchedule.class));
    }
}
