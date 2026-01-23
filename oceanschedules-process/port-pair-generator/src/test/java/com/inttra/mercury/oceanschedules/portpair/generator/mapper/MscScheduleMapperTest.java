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

public class MscScheduleMapperTest {

    @Mock
    private CarrierConfig mscCarrierConfig;

    @Mock
    private EnrichmentService enrichmentService;

    private MscScheduleMapper mscScheduleMapper;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(mscCarrierConfig.getScacs()).thenReturn(Collections.singletonList("MSCU"));
        doNothing().when(enrichmentService).enrichInttraSchedule(any(InttraSchedule.class));
        mscScheduleMapper = new MscScheduleMapper(null, null, mscCarrierConfig, enrichmentService);
    }

    @Test
    public void testGetScacCodes() {
        List<String> scacs = mscScheduleMapper.getScacCodes();
        
        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertEquals("MSCU", scacs.get(0));
    }

    @Test
    public void testCreateInttraSchedules_WithDirectSchedule() {
        String jsonResponse = "{\"MSCSchedule\":{\"Transactions\":[{" +
                "\"Schedules\":[{" +
                "\"Carrier\":{\"Code\":\"MSCU\",\"Description\":\"MSC\"}," +
                "\"Service\":{\"Code\":\"SVC1\",\"Description\":\"SERVICE1\"}," +
                "\"TransportationMeansName\":\"MSC VESSEL\"," +
                "\"IMONumber\":\"9123456\"," +
                "\"Voyages\":[{\"Type\":\"Inbound\",\"Description\":\"001N\"}]," +
                "\"Calls\":[" +
                "{\"Type\":\"POL\",\"Code\":\"USNYC\",\"Name\":\"NEW YORK\",\"EHF\":{\"Code\":\"TERM1\",\"Description\":\"Terminal 1\"},\"CallDates\":[{\"Type\":\"ETD\",\"CallDateTime\":\"2024-01-15T10:00:00\"}]}," +
                "{\"Type\":\"POD\",\"Code\":\"GBLON\",\"Name\":\"LONDON\",\"EHF\":{\"Code\":\"TERM2\",\"Description\":\"Terminal 2\"},\"CallDates\":[{\"Type\":\"ETA\",\"CallDateTime\":\"2024-01-25T14:30:00\"},{\"Type\":\"CargoClosing\",\"CallDateTime\":\"2024-01-14T16:00:00\"},{\"Type\":\"SICutoff\",\"CallDateTime\":\"2024-01-14T12:00:00\"},{\"Type\":\"VGMCutoff\",\"CallDateTime\":\"2024-01-14T15:00:00\"}]}" +
                "]" +
                "}]" +
                "}]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = mscScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("MSCU", schedule.getScac());
        assertEquals("MSC VESSEL", schedule.getVesselName());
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
        String jsonResponse = "{\"MSCSchedule\":{\"Transactions\":[{" +
                "\"Schedules\":[{" +
                "\"Carrier\":{\"Code\":\"MSCU\",\"Description\":\"MSC\"}," +
                "\"Service\":{\"Code\":\"SVC2\",\"Description\":\"SERVICE2\"}," +
                "\"TransportationMeansName\":\"MSC SHIP\"," +
                "\"IMONumber\":\"9654321\"," +
                "\"Voyages\":[{\"Type\":\"Inbound\",\"Description\":\"002N\"}]," +
                "\"Calls\":[" +
                "{\"Type\":\"POL\",\"Code\":\"CNSHA\",\"Name\":\"SHANGHAI\",\"EHF\":{\"Code\":\"T1\",\"Description\":\"Terminal 1\"},\"CallDates\":[{\"Type\":\"ETD\",\"CallDateTime\":\"2024-02-10T08:00:00\"}]}," +
                "{\"Type\":\"POD\",\"Code\":\"SGSIN\",\"Name\":\"SINGAPORE\",\"EHF\":{\"Code\":\"T2\",\"Description\":\"Terminal 2\"},\"CallDates\":[{\"Type\":\"ETA\",\"CallDateTime\":\"2024-02-20T16:00:00\"},{\"Type\":\"CargoClosing\",\"CallDateTime\":\"2024-02-09T18:00:00\"},{\"Type\":\"SICutoff\",\"CallDateTime\":\"2024-02-09T10:00:00\"},{\"Type\":\"VGMCutoff\",\"CallDateTime\":\"2024-02-09T15:00:00\"}]}" +
                "]" +
                "}," +
                "{" +
                "\"Carrier\":{\"Code\":\"MSCU\",\"Description\":\"MSC\"}," +
                "\"Service\":{\"Code\":\"SVC3\",\"Description\":\"SERVICE3\"}," +
                "\"TransportationMeansName\":\"MSC FEEDER\"," +
                "\"IMONumber\":\"9234567\"," +
                "\"Voyages\":[{\"Type\":\"Inbound\",\"Description\":\"003N\"}]," +
                "\"Calls\":[" +
                "{\"Type\":\"POL\",\"Code\":\"SGSIN\",\"Name\":\"SINGAPORE\",\"EHF\":{\"Code\":\"T3\",\"Description\":\"Terminal 3\"},\"CallDates\":[{\"Type\":\"ETD\",\"CallDateTime\":\"2024-02-22T08:00:00\"}]}," +
                "{\"Type\":\"POD\",\"Code\":\"GBLON\",\"Name\":\"LONDON\",\"EHF\":{\"Code\":\"T4\",\"Description\":\"Terminal 4\"},\"CallDates\":[{\"Type\":\"ETA\",\"CallDateTime\":\"2024-03-05T16:00:00\"}]}" +
                "]" +
                "}" +
                "]" +
                "}]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = mscScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("MSCU", schedule.getScac());
        assertEquals(2, schedule.getLegs().size());
        assertEquals("GBLON", schedule.getDestinationUnloc());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMultipleTransactions() {
        String jsonResponse = "{\"MSCSchedule\":{\"Transactions\":[" +
                "{\"Schedules\":[{\"Carrier\":{\"Code\":\"MSCU\",\"Description\":\"MSC\"},\"Service\":{\"Code\":\"SVC1\",\"Description\":\"SERVICE1\"},\"TransportationMeansName\":\"VESSEL1\",\"IMONumber\":\"9111111\",\"Voyages\":[{\"Description\":\"001N\"}],\"Calls\":[{\"Type\":\"POL\",\"Code\":\"USNYC\",\"EHF\":{\"Code\":\"T1\",\"Description\":\"Terminal 1\"},\"CallDates\":[{\"Type\":\"ETD\",\"CallDateTime\":\"2024-01-15T10:00:00\"}]},{\"Type\":\"POD\",\"Code\":\"GBLON\",\"EHF\":{\"Code\":\"T2\",\"Description\":\"Terminal 2\"},\"CallDates\":[{\"Type\":\"ETA\",\"CallDateTime\":\"2024-01-25T14:30:00\"}]}]}]}," +
                "{\"Schedules\":[{\"Carrier\":{\"Code\":\"MSCU\",\"Description\":\"MSC\"},\"Service\":{\"Code\":\"SVC2\",\"Description\":\"SERVICE2\"},\"TransportationMeansName\":\"VESSEL2\",\"IMONumber\":\"9222222\",\"Voyages\":[{\"Description\":\"002N\"}],\"Calls\":[{\"Type\":\"POL\",\"Code\":\"USNYC\",\"EHF\":{\"Code\":\"T3\",\"Description\":\"Terminal 3\"},\"CallDates\":[{\"Type\":\"ETD\",\"CallDateTime\":\"2024-01-16T10:00:00\"}]},{\"Type\":\"POD\",\"Code\":\"DEHAM\",\"EHF\":{\"Code\":\"T4\",\"Description\":\"Terminal 4\"},\"CallDates\":[{\"Type\":\"ETA\",\"CallDateTime\":\"2024-01-26T14:30:00\"}]}]}]}" +
                "]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = mscScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(2, schedules.size());
        
        verify(enrichmentService, times(2)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithEmptyResponse() {
        String jsonResponse = "{\"MSCSchedule\":{\"Transactions\":[]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = mscScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithNullResponse() {
        String jsonResponse = "{\"MSCSchedule\":{\"Transactions\":[]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = mscScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMissingCutoffDates() {
        String jsonResponse = "{\"MSCSchedule\":{\"Transactions\":[{" +
                "\"Schedules\":[{" +
                "\"Carrier\":{\"Code\":\"MSCU\",\"Description\":\"MSC\"}," +
                "\"Service\":{\"Code\":\"SVC1\",\"Description\":\"SERVICE1\"}," +
                "\"TransportationMeansName\":\"MSC VESSEL\"," +
                "\"IMONumber\":\"9123456\"," +
                "\"Voyages\":[{\"Description\":\"001N\"}]," +
                "\"Calls\":[" +
                "{\"Type\":\"POL\",\"Code\":\"USNYC\",\"EHF\":{\"Code\":\"T1\",\"Description\":\"Terminal 1\"},\"CallDates\":[{\"Type\":\"ETD\",\"CallDateTime\":\"2024-01-15T10:00:00\"}]}," +
                "{\"Type\":\"POD\",\"Code\":\"GBLON\",\"EHF\":{\"Code\":\"T2\",\"Description\":\"Terminal 2\"},\"CallDates\":[{\"Type\":\"ETA\",\"CallDateTime\":\"2024-01-25T14:30:00\"}]}" +
                "]" +
                "}]" +
                "}]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = mscScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("MSC VESSEL", schedule.getVesselName());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedules_WithMissingVesselCode() {
        String jsonResponse = "{\"MSCSchedule\":{\"Transactions\":[{" +
                "\"Schedules\":[{" +
                "\"Carrier\":{\"Code\":\"MSCU\",\"Description\":\"MSC\"}," +
                "\"Service\":{\"Code\":\"SVC1\",\"Description\":\"SERVICE1\"}," +
                "\"TransportationMeansName\":\"MSC VESSEL\"," +
                "\"Voyages\":[{\"Description\":\"001N\"}]," +
                "\"Calls\":[" +
                "{\"Type\":\"POL\",\"Code\":\"USNYC\",\"EHF\":{\"Code\":\"T1\",\"Description\":\"Terminal 1\"},\"CallDates\":[{\"Type\":\"ETD\",\"CallDateTime\":\"2024-01-15T10:00:00\"}]}," +
                "{\"Type\":\"POD\",\"Code\":\"GBLON\",\"EHF\":{\"Code\":\"T2\",\"Description\":\"Terminal 2\"},\"CallDates\":[{\"Type\":\"ETA\",\"CallDateTime\":\"2024-01-25T14:30:00\"}]}" +
                "]" +
                "}]" +
                "}]}}";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = mscScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        assertEquals("MSC VESSEL", schedule.getVesselName());
        
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }
}
