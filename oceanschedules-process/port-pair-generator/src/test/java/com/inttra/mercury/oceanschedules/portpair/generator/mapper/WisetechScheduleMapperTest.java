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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class WisetechScheduleMapperTest {

    private WisetechScheduleMapper wisetechScheduleMapper;
    private EnrichmentService enrichmentService;
    private CarrierConfig wisetechCarrierConfig;

    @BeforeEach
    public void setUp() {
        PortPairGeneratorConfig config = mock(PortPairGeneratorConfig.class);
        APIClient apiClient = mock(APIClient.class);
        enrichmentService = mock(EnrichmentService.class);
        
        wisetechCarrierConfig = new CarrierConfig();
        wisetechCarrierConfig.setName("wisetech");
        wisetechCarrierConfig.setScacs(Arrays.asList("WTCH"));
        
        wisetechScheduleMapper = new WisetechScheduleMapper(config, apiClient, wisetechCarrierConfig, enrichmentService);
        
        // Mock enrichment service to do nothing
        doNothing().when(enrichmentService).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testGetScacCodes() {
        List<String> scacs = wisetechScheduleMapper.getScacCodes();
        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertEquals("WTCH", scacs.get(0));
    }

    @Test
    public void testCreateInttraSchedulesForDirectSchedule() throws Exception {
        String jsonResponse = loadResource("wisetechResponseDirect.json");
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = wisetechScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        // Verify carrier information
        assertEquals("WTCH", schedule.getScac());
        
        // Verify vessel information from first liner leg
        assertEquals("WISETECH OCEAN", schedule.getVesselName());
        assertEquals("001W", schedule.getVoyageNumber());
        assertEquals("9123456", schedule.getImoNumber());
        assertEquals("FE1", schedule.getServiceName());
        
        // Verify origin information
        assertEquals("CNSHA", schedule.getOriginUnloc());
        assertNotNull(schedule.getOriginDepartureDate());
        assertEquals(LocalDateTime.of(2025, 10, 20, 8, 0, 0), schedule.getOriginDepartureDate());
        
        // Verify destination information
        assertEquals("USNYC", schedule.getDestinationUnloc());
        assertNotNull(schedule.getDestinationArrivalDate());
        assertEquals(LocalDateTime.of(2025, 11, 15, 14, 30, 0), schedule.getDestinationArrivalDate());
        
        // Verify schedule type
        assertEquals("direct", schedule.getScheduleType());
        
        // For direct schedules, legs should be null
        assertNull(schedule.getLegs());
        
        // Verify cutoff dates
        assertNotNull(schedule.getTerminalCutoff());
        assertEquals(LocalDateTime.of(2025, 10, 18, 16, 0, 0), schedule.getTerminalCutoff());
        
        assertNotNull(schedule.getSiCutoff());
        assertEquals(LocalDateTime.of(2025, 10, 19, 10, 0, 0), schedule.getSiCutoff());
        
        assertNotNull(schedule.getVgmCutoff());
        assertEquals(LocalDateTime.of(2025, 10, 19, 12, 0, 0), schedule.getVgmCutoff());
        
        assertNotNull(schedule.getHazBkCutoff());
        assertEquals(LocalDateTime.of(2025, 10, 18, 12, 0, 0), schedule.getHazBkCutoff());
        
        assertNotNull(schedule.getReeferCutoff());
        assertEquals(LocalDateTime.of(2025, 10, 18, 18, 0, 0), schedule.getReeferCutoff());
        
        // Verify enrichment service was called
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedulesForTransshipmentSchedule() throws Exception {
        String jsonResponse = loadResource("wisetechResponseTransshipment.json");
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = wisetechScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        
        // Verify carrier information
        assertEquals("WTCH", schedule.getScac());
        
        // Verify vessel information from first liner leg
        assertEquals("WISETECH PACIFIC", schedule.getVesselName());
        assertEquals("002E", schedule.getVoyageNumber());
        assertEquals("9234567", schedule.getImoNumber());
        assertEquals("TP1", schedule.getServiceName());
        
        // Verify origin information (first leg)
        assertEquals("CNSHA", schedule.getOriginUnloc());
        assertNotNull(schedule.getOriginDepartureDate());
        assertEquals(LocalDateTime.of(2025, 10, 20, 8, 0, 0), schedule.getOriginDepartureDate());
        
        // Verify destination information (last leg)
        assertEquals("USNYC", schedule.getDestinationUnloc());
        assertNotNull(schedule.getDestinationArrivalDate());
        assertEquals(LocalDateTime.of(2025, 11, 10, 16, 30, 0), schedule.getDestinationArrivalDate());
        
        // Verify schedule type
        assertEquals("transshipment", schedule.getScheduleType());
        
        // For transshipment schedules, legs should be present
        assertNotNull(schedule.getLegs());
        assertEquals(3, schedule.getLegs().size());
        
        // Verify first leg (Sea - Liner)
        InttraLeg firstLeg = schedule.getLegs().get(0);
        assertEquals(1, firstLeg.getSequence().intValue());
        assertEquals("9234567", firstLeg.getTransportID());
        assertEquals("TP1", firstLeg.getServiceName());
        assertEquals("Liner", firstLeg.getTransportType());
        assertEquals("WISETECH PACIFIC", firstLeg.getTransportName());
        assertEquals("002E", firstLeg.getConveyanceNumber());
        assertEquals("CNSHA", firstLeg.getDepartureUnloc());
        assertEquals("SGSIN", firstLeg.getArrivalUnloc());
        assertFalse(firstLeg.getTransshipmentIndicator());
        
        // Verify second leg (Feeder) - should have transportID, serviceName, conveyanceNumber
        InttraLeg secondLeg = schedule.getLegs().get(1);
        assertEquals(2, secondLeg.getSequence().intValue());
        assertEquals("9111111", secondLeg.getTransportID()); // Should be mapped from Voyage.Vessel.ImoNumber
        assertEquals("LOCAL", secondLeg.getServiceName()); // Should be mapped from TradeLane.Code
        assertEquals("Feeder", secondLeg.getTransportType());
        assertEquals("Feeder", secondLeg.getTransportName());
        assertEquals("F001", secondLeg.getConveyanceNumber()); // Should be mapped from Voyage.Code
        assertEquals("SGSIN", secondLeg.getDepartureUnloc());
        assertEquals("USOAK", secondLeg.getArrivalUnloc());
        assertTrue(secondLeg.getTransshipmentIndicator());
        
        // Verify third leg (Sea - Liner with service name from TradeLane.Name)
        InttraLeg thirdLeg = schedule.getLegs().get(2);
        assertEquals(3, thirdLeg.getSequence().intValue());
        assertEquals("9345678", thirdLeg.getTransportID());
        assertEquals("Atlantic Express", thirdLeg.getServiceName()); // From TradeLane.Name since Code is null
        assertEquals("Liner", thirdLeg.getTransportType());
        assertEquals("WISETECH ATLANTIC", thirdLeg.getTransportName());
        assertEquals("003W", thirdLeg.getConveyanceNumber());
        assertEquals("USOAK", thirdLeg.getDepartureUnloc());
        assertEquals("USNYC", thirdLeg.getArrivalUnloc());
        assertTrue(thirdLeg.getTransshipmentIndicator());
        
        // Verify enrichment service was called
        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedulesWithEmptyResponse() {
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse("[]");
        
        Set<InttraSchedule> schedules = wisetechScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        
        // Verify enrichment service was not called
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testCreateInttraSchedulesWithNullLegs() {
        String jsonResponse = "[{\"Carrier\":{\"Code\":\"WTCH\",\"Name\":\"Wisetech Carrier\"},\"Legs\":null}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = wisetechScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
        
        // Verify enrichment service was not called since schedule creation failed
        verify(enrichmentService, never()).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    public void testVesselNameTBDWhenNotProvided() throws Exception {
        String jsonResponse = "[{" +
                "\"Carrier\":{\"Code\":\"WTCH\",\"Name\":\"Wisetech Carrier\"}," +
                "\"Legs\":[{" +
                "\"Voyage\":{\"Code\":\"001W\",\"Vessel\":{\"ImoNumber\":\"9123456\",\"VesselName\":null}}," +
                "\"LoadPort\":{\"Unloco\":\"CNSHA\",\"Name\":\"Shanghai\"}," +
                "\"Etd\":\"2025-10-20T08:00:00\"," +
                "\"DischargePort\":{\"Unloco\":\"USNYC\",\"Name\":\"New York\"}," +
                "\"Eta\":\"2025-11-15T14:30:00\"," +
                "\"LegType\":\"Sea\"" +
                "}]}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = wisetechScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        assertEquals("TBD", schedule.getVesselName());
    }

    @Test
    public void testVoyageNumberTBDWhenNotProvided() throws Exception {
        String jsonResponse = "[{" +
                "\"Carrier\":{\"Code\":\"WTCH\",\"Name\":\"Wisetech Carrier\"}," +
                "\"Legs\":[{" +
                "\"Voyage\":{\"Code\":null,\"Vessel\":{\"ImoNumber\":\"9123456\",\"VesselName\":\"TEST VESSEL\"}}," +
                "\"LoadPort\":{\"Unloco\":\"CNSHA\",\"Name\":\"Shanghai\"}," +
                "\"Etd\":\"2025-10-20T08:00:00\"," +
                "\"DischargePort\":{\"Unloco\":\"USNYC\",\"Name\":\"New York\"}," +
                "\"Eta\":\"2025-11-15T14:30:00\"," +
                "\"LegType\":\"Sea\"" +
                "}]}]";
        
        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);
        
        Set<InttraSchedule> schedules = wisetechScheduleMapper.createInttraSchedules(externalAPIResponse);
        
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
        
        InttraSchedule schedule = schedules.iterator().next();
        assertEquals("TBD", schedule.getVoyageNumber());
    }

    @Test
    public void testScacReplacementFromSlsdToSblf() {
        String jsonResponse = "[{" +
                "\"Carrier\":{\"Code\":\"SLSD\",\"Name\":\"Some Carrier\"}," +
                "\"Legs\":[{" +
                "\"Voyage\":{\"Code\":\"001W\",\"Vessel\":{\"ImoNumber\":\"9123456\",\"VesselName\":\"TEST VESSEL\"}}," +
                "\"LoadPort\":{\"Unloco\":\"CNSHA\",\"Name\":\"Shanghai\"}," +
                "\"Etd\":\"2025-10-20T08:00:00\"," +
                "\"DischargePort\":{\"Unloco\":\"USNYC\",\"Name\":\"New York\"}," +
                "\"Eta\":\"2025-11-15T14:30:00\"," +
                "\"LegType\":\"Sea\"" +
                "}]}]";

        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);

        Set<InttraSchedule> schedules = wisetechScheduleMapper.createInttraSchedules(externalAPIResponse);

        assertNotNull(schedules);
        assertEquals(1, schedules.size());

        InttraSchedule schedule = schedules.iterator().next();
        assertEquals("SBLF", schedule.getScac(), "SLSD carrier code should be replaced with SBLF");
    }

    @Test
    public void testScacNotReplacedForUnmappedCode() {
        String jsonResponse = "[{" +
                "\"Carrier\":{\"Code\":\"OOLU\",\"Name\":\"Some Carrier\"}," +
                "\"Legs\":[{" +
                "\"Voyage\":{\"Code\":\"001W\",\"Vessel\":{\"ImoNumber\":\"9123456\",\"VesselName\":\"TEST VESSEL\"}}," +
                "\"LoadPort\":{\"Unloco\":\"CNSHA\",\"Name\":\"Shanghai\"}," +
                "\"Etd\":\"2025-10-20T08:00:00\"," +
                "\"DischargePort\":{\"Unloco\":\"USNYC\",\"Name\":\"New York\"}," +
                "\"Eta\":\"2025-11-15T14:30:00\"," +
                "\"LegType\":\"Sea\"" +
                "}]}]";

        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);

        Set<InttraSchedule> schedules = wisetechScheduleMapper.createInttraSchedules(externalAPIResponse);

        assertNotNull(schedules);
        assertEquals(1, schedules.size());

        InttraSchedule schedule = schedules.iterator().next();
        assertEquals("OOLU", schedule.getScac(), "Carrier code not in replacement map should remain unchanged");
    }

    @Test
    public void testScacIsNullWhenCarrierIsNull() {
        String jsonResponse = "[{" +
                "\"Carrier\":null," +
                "\"Legs\":[{" +
                "\"Voyage\":{\"Code\":\"001W\",\"Vessel\":{\"ImoNumber\":\"9123456\",\"VesselName\":\"TEST VESSEL\"}}," +
                "\"LoadPort\":{\"Unloco\":\"CNSHA\",\"Name\":\"Shanghai\"}," +
                "\"Etd\":\"2025-10-20T08:00:00\"," +
                "\"DischargePort\":{\"Unloco\":\"USNYC\",\"Name\":\"New York\"}," +
                "\"Eta\":\"2025-11-15T14:30:00\"," +
                "\"LegType\":\"Sea\"" +
                "}]}]";

        ExternalAPIResponse externalAPIResponse = new ExternalAPIResponse();
        externalAPIResponse.setCarrierAPIResponse(jsonResponse);

        Set<InttraSchedule> schedules = wisetechScheduleMapper.createInttraSchedules(externalAPIResponse);

        assertNotNull(schedules);
        assertEquals(1, schedules.size());

        InttraSchedule schedule = schedules.iterator().next();
        assertNull(schedule.getScac(), "SCAC should be null when carrier is null");
    }

    private String loadResource(String fileName) throws IOException {
        String resourcePath = "src/test/resources/" + fileName;
        return new String(Files.readAllBytes(Paths.get(resourcePath)));
    }
}
