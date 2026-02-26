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
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class HapagLloydScheduleMapperTest {

    private HapagLloydScheduleMapper mapper;
    private EnrichmentService enrichmentService;
    private CarrierConfig carrierConfig;

    // Helper to build a nested transport JSON block
    private static String vesselTransport(String vesselName, String vesselIMO, String serviceCode, String exportVoyage) {
        StringBuilder sb = new StringBuilder("\"transport\":{\"modeOfTransport\":\"VESSEL\"");
        sb.append(",\"servicePartners\":[{\"carrierServiceCode\":\"").append(serviceCode).append("\"");
        sb.append(",\"carrierExportVoyageNumber\":\"").append(exportVoyage).append("\"}]");
        if (vesselName != null || vesselIMO != null) {
            sb.append(",\"vessel\":{");
            boolean needComma = false;
            if (vesselIMO != null) {
                sb.append("\"vesselIMONumber\":\"").append(vesselIMO).append("\"");
                needComma = true;
            }
            if (vesselName != null) {
                if (needComma) sb.append(",");
                sb.append("\"name\":\"").append(vesselName).append("\"");
            }
            sb.append("}");
        }
        sb.append("}");
        return sb.toString();
    }

    private static String nonVesselTransport(String mode, String serviceCode, String exportVoyage) {
        return "\"transport\":{\"modeOfTransport\":\"" + mode + "\"" +
                ",\"servicePartners\":[{\"carrierServiceCode\":\"" + serviceCode + "\"" +
                ",\"carrierExportVoyageNumber\":\"" + exportVoyage + "\"}]}";
    }

    @BeforeEach
    public void setUp() {
        PortPairGeneratorConfig config = mock(PortPairGeneratorConfig.class);
        APIClient apiClient = mock(APIClient.class);
        enrichmentService = mock(EnrichmentService.class);

        carrierConfig = new CarrierConfig();
        carrierConfig.setName("hapaglloyd");
        carrierConfig.setScacs(Collections.singletonList("HLCU"));

        mapper = new HapagLloydScheduleMapper(config, apiClient, carrierConfig, enrichmentService);

        doNothing().when(enrichmentService).enrichInttraSchedule(any(InttraSchedule.class));
    }

    @Test
    void testGetScacCodes() {
        List<String> scacs = mapper.getScacCodes();
        assertNotNull(scacs);
        assertEquals(1, scacs.size());
        assertEquals("HLCU", scacs.get(0));
    }

    // -------------------------------------------------------------------------
    // Full sample response test — mirrors HapagLloydSampleResponse.json
    // -------------------------------------------------------------------------
    @Test
    void testCreateInttraSchedules_WithSampleResponse() {
        String json = "[{" +
                "\"placeOfReceipt\":{\"facilityTypeCode\":\"POTE\",\"location\":{\"locationName\":\"NEW YORK, NY\",\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-02-23T02:00:00-05:00\"}," +
                "\"placeOfDelivery\":{\"facilityTypeCode\":\"POTE\",\"location\":{\"locationName\":\"MELBOURNE\",\"UNLocationCode\":\"AUMEL\"},\"dateTime\":\"2026-04-21T07:00:00+10:00\"}," +
                "\"cutOffTimes\":[" +
                "{\"cutOffDateTimeCode\":\"FCO\",\"cutOffDateTime\":\"2026-02-19T16:00:00-05:00\"}," +
                "{\"cutOffDateTimeCode\":\"DGC\",\"cutOffDateTime\":\"2026-02-19T16:00:00-05:00\"}," +
                "{\"cutOffDateTimeCode\":\"RCO\",\"cutOffDateTime\":\"2026-02-19T16:00:00-05:00\"}," +
                "{\"cutOffDateTimeCode\":\"VCO\",\"cutOffDateTime\":\"2026-02-19T16:00:00-05:00\"}," +
                "{\"cutOffDateTimeCode\":\"DCO\",\"cutOffDateTime\":\"2026-02-18T17:00:00-05:00\"}" +
                "]," +
                "\"legs\":[" +
                "{\"sequenceNumber\":1," +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-02-23T02:00:00-05:00\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"MYTPP\"},\"dateTime\":\"2026-03-30T01:00:00+08:00\"}," +
                vesselTransport("MAERSK SHAMS", "9726669", "US1", "607W") +
                "},{\"sequenceNumber\":2," +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"MYTPP\"},\"dateTime\":\"2026-04-06T19:00:00+08:00\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"AUMEL\"},\"dateTime\":\"2026-04-21T07:00:00+10:00\"}," +
                vesselTransport("COSCO PHILIPPINES", "9448762", "SAL", "614S") +
                "}]," +
                "\"solutionNumber\":1,\"transitTime\":57" +
                "}]";

        ExternalAPIResponse response = ExternalAPIResponse.builder().carrierAPIResponse(json).build();
        Set<InttraSchedule> schedules = mapper.createInttraSchedules(response);

        assertNotNull(schedules);
        assertEquals(1, schedules.size());

        InttraSchedule schedule = schedules.iterator().next();

        // Schedule-level: scac
        assertEquals("HLCU", schedule.getScac());

        // Schedule-level: linerLeg fields (first VESSEL/Liner leg = leg 1)
        assertEquals("MAERSK SHAMS", schedule.getVesselName());
        assertEquals("607W", schedule.getVoyageNumber());
        assertEquals("9726669", schedule.getImoNumber());
        assertEquals("US1", schedule.getServiceName());

        // Schedule-level: origin from placeOfReceipt
        assertEquals("USNYC", schedule.getOriginUnloc());
        assertEquals(LocalDateTime.of(2026, 2, 23, 2, 0, 0), schedule.getOriginDepartureDate());

        // Schedule-level: destination from placeOfDelivery
        assertEquals("AUMEL", schedule.getDestinationUnloc());
        assertEquals(LocalDateTime.of(2026, 4, 21, 7, 0, 0), schedule.getDestinationArrivalDate());

        // Cutoffs
        assertEquals(LocalDateTime.of(2026, 2, 19, 16, 0, 0), schedule.getTerminalCutoff());
        assertEquals(LocalDateTime.of(2026, 2, 18, 17, 0, 0), schedule.getSiCutoff());
        assertEquals(LocalDateTime.of(2026, 2, 19, 16, 0, 0), schedule.getHazBkCutoff());
        assertEquals(LocalDateTime.of(2026, 2, 19, 16, 0, 0), schedule.getVgmCutoff());
        assertEquals(LocalDateTime.of(2026, 2, 19, 16, 0, 0), schedule.getReeferCutoff());

        // Legs
        assertNotNull(schedule.getLegs());
        assertEquals(2, schedule.getLegs().size());

        // Leg 1
        InttraLeg leg1 = schedule.getLegs().get(0);
        assertEquals(1, leg1.getSequence());
        assertEquals("9726669", leg1.getTransportID());
        assertEquals("US1", leg1.getServiceName());
        assertEquals("Liner", leg1.getTransportType());
        assertEquals("MAERSK SHAMS", leg1.getTransportName());
        assertEquals("607W", leg1.getConveyanceNumber());
        assertEquals("USNYC", leg1.getDepartureUnloc());
        assertEquals(LocalDateTime.of(2026, 2, 23, 2, 0, 0), leg1.getDepartureDepartureDate());
        assertEquals("MYTPP", leg1.getArrivalUnloc());
        assertEquals(LocalDateTime.of(2026, 3, 30, 1, 0, 0), leg1.getArrivalArrivalDate());
        assertFalse(leg1.getTransshipmentIndicator());

        // Leg 2
        InttraLeg leg2 = schedule.getLegs().get(1);
        assertEquals(2, leg2.getSequence());
        assertEquals("9448762", leg2.getTransportID());
        assertEquals("SAL", leg2.getServiceName());
        assertEquals("Liner", leg2.getTransportType());
        assertEquals("COSCO PHILIPPINES", leg2.getTransportName());
        assertEquals("614S", leg2.getConveyanceNumber());
        assertEquals("MYTPP", leg2.getDepartureUnloc());
        assertEquals("AUMEL", leg2.getArrivalUnloc());
        assertTrue(leg2.getTransshipmentIndicator());

        verify(enrichmentService, times(1)).enrichInttraSchedule(any(InttraSchedule.class));
    }

    // -------------------------------------------------------------------------
    // Single leg — direct schedule
    // -------------------------------------------------------------------------
    @Test
    void testCreateInttraSchedules_SingleLeg() {
        String json = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-02-23T02:00:00-05:00\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-03-05T14:00:00+01:00\"}," +
                "\"cutOffTimes\":[]," +
                "\"legs\":[{\"sequenceNumber\":1," +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-02-23T02:00:00-05:00\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-03-05T14:00:00+01:00\"}," +
                vesselTransport("HAPAG EXPRESS", "9876543", "AL1", "234N") +
                "}]}]";

        ExternalAPIResponse response = ExternalAPIResponse.builder().carrierAPIResponse(json).build();
        Set<InttraSchedule> schedules = mapper.createInttraSchedules(response);

        assertEquals(1, schedules.size());
        InttraSchedule schedule = schedules.iterator().next();

        assertEquals("HLCU", schedule.getScac());
        assertEquals("HAPAG EXPRESS", schedule.getVesselName());
        assertEquals("234N", schedule.getVoyageNumber());
        assertEquals("9876543", schedule.getImoNumber());
        assertEquals("AL1", schedule.getServiceName());
        assertEquals("USNYC", schedule.getOriginUnloc());
        assertEquals("DEHAM", schedule.getDestinationUnloc());

        // Single leg assertions
        assertNotNull(schedule.getLegs());
        assertEquals(1, schedule.getLegs().size());
        assertFalse(schedule.getLegs().get(0).getTransshipmentIndicator());
    }

    // -------------------------------------------------------------------------
    // VESSEL mode with missing vessel name → transportName = TBD
    // -------------------------------------------------------------------------
    @Test
    void testCreateInttraSchedules_VesselWithMissingName() {
        String json = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-01-15T10:00:00-05:00\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-01-25T14:00:00+01:00\"}," +
                "\"cutOffTimes\":[]," +
                "\"legs\":[{\"sequenceNumber\":1," +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-01-15T10:00:00-05:00\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-01-25T14:00:00+01:00\"}," +
                // VESSEL with IMO but NO vessel name
                "\"transport\":{\"modeOfTransport\":\"VESSEL\",\"servicePartners\":[{\"carrierServiceCode\":\"AL1\",\"carrierExportVoyageNumber\":\"234N\"}],\"vessel\":{\"vesselIMONumber\":\"9876543\"}}" +
                "}]}]";

        ExternalAPIResponse response = ExternalAPIResponse.builder().carrierAPIResponse(json).build();
        Set<InttraSchedule> schedules = mapper.createInttraSchedules(response);

        InttraSchedule schedule = schedules.iterator().next();
        assertEquals("TBD", schedule.getVesselName());
        assertEquals("9876543", schedule.getImoNumber());

        InttraLeg leg = schedule.getLegs().get(0);
        assertEquals("TBD", leg.getTransportName());
        assertEquals("9876543", leg.getTransportID());
        assertEquals("Liner", leg.getTransportType());
    }

    // -------------------------------------------------------------------------
    // VESSEL mode with missing IMO → transportID = 9999999
    // -------------------------------------------------------------------------
    @Test
    void testCreateInttraSchedules_VesselWithMissingIMO() {
        String json = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-01-15T10:00:00-05:00\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-01-25T14:00:00+01:00\"}," +
                "\"cutOffTimes\":[]," +
                "\"legs\":[{\"sequenceNumber\":1," +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-01-15T10:00:00-05:00\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-01-25T14:00:00+01:00\"}," +
                // VESSEL with name but NO IMO
                "\"transport\":{\"modeOfTransport\":\"VESSEL\",\"servicePartners\":[{\"carrierServiceCode\":\"AL1\",\"carrierExportVoyageNumber\":\"234N\"}],\"vessel\":{\"name\":\"HAPAG EXPRESS\"}}" +
                "}]}]";

        ExternalAPIResponse response = ExternalAPIResponse.builder().carrierAPIResponse(json).build();
        Set<InttraSchedule> schedules = mapper.createInttraSchedules(response);

        InttraSchedule schedule = schedules.iterator().next();
        assertEquals("HAPAG EXPRESS", schedule.getVesselName());
        assertEquals("9999999", schedule.getImoNumber());

        InttraLeg leg = schedule.getLegs().get(0);
        assertEquals("HAPAG EXPRESS", leg.getTransportName());
        assertEquals("9999999", leg.getTransportID());
        assertEquals("Liner", leg.getTransportType());
    }

    // -------------------------------------------------------------------------
    // VESSEL with BOTH name and IMO missing → transportType = modeOfTransport (not Liner)
    // -------------------------------------------------------------------------
    @Test
    void testCreateInttraSchedules_VesselWithNoNameAndNoIMO() {
        String json = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-01-15T10:00:00-05:00\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-01-25T14:00:00+01:00\"}," +
                "\"cutOffTimes\":[]," +
                "\"legs\":[{\"sequenceNumber\":1," +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-01-15T10:00:00-05:00\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-01-25T14:00:00+01:00\"}," +
                // VESSEL with no vessel object at all
                "\"transport\":{\"modeOfTransport\":\"VESSEL\",\"servicePartners\":[{\"carrierServiceCode\":\"AL1\",\"carrierExportVoyageNumber\":\"234N\"}]}" +
                "}]}]";

        ExternalAPIResponse response = ExternalAPIResponse.builder().carrierAPIResponse(json).build();
        Set<InttraSchedule> schedules = mapper.createInttraSchedules(response);

        InttraSchedule schedule = schedules.iterator().next();
        // No liner leg found → schedule-level vessel info is null
        assertNull(schedule.getVesselName());
        assertNull(schedule.getImoNumber());

        InttraLeg leg = schedule.getLegs().get(0);
        assertEquals("VESSEL", leg.getTransportType());
        assertEquals("TBD", leg.getTransportName());
        assertEquals("9999999", leg.getTransportID());
    }

    // -------------------------------------------------------------------------
    // Non-VESSEL mode → transportID = N/A, transportType = modeOfTransport
    // -------------------------------------------------------------------------
    @Test
    void testCreateInttraSchedules_NonVesselMode() {
        String json = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USCHI\"},\"dateTime\":\"2026-01-10T08:00:00-06:00\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-01-25T14:00:00+01:00\"}," +
                "\"cutOffTimes\":[]," +
                "\"legs\":[" +
                "{\"sequenceNumber\":1," +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"USCHI\"},\"dateTime\":\"2026-01-10T08:00:00-06:00\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-01-12T10:00:00-05:00\"}," +
                nonVesselTransport("RAIL", "RAIL1", "R123") +
                "},{\"sequenceNumber\":2," +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-01-13T10:00:00-05:00\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-01-25T14:00:00+01:00\"}," +
                vesselTransport("HAPAG EXPRESS", "9876543", "AL1", "234N") +
                "}]}]";

        ExternalAPIResponse response = ExternalAPIResponse.builder().carrierAPIResponse(json).build();
        Set<InttraSchedule> schedules = mapper.createInttraSchedules(response);

        InttraSchedule schedule = schedules.iterator().next();

        // linerLeg is the second leg (VESSEL), so schedule-level vessel info comes from there
        assertEquals("HAPAG EXPRESS", schedule.getVesselName());
        assertEquals("9876543", schedule.getImoNumber());
        assertEquals("AL1", schedule.getServiceName());
        assertEquals("234N", schedule.getVoyageNumber());

        // Origin/destination from placeOfReceipt/placeOfDelivery
        assertEquals("USCHI", schedule.getOriginUnloc());
        assertEquals("DEHAM", schedule.getDestinationUnloc());

        // Leg 1 — RAIL
        InttraLeg railLeg = schedule.getLegs().get(0);
        assertEquals("N/A", railLeg.getTransportID());
        assertEquals("RAIL", railLeg.getTransportType());
        assertEquals("RAIL", railLeg.getTransportName());
        assertEquals("R123", railLeg.getConveyanceNumber());
        assertEquals("RAIL1", railLeg.getServiceName());
        assertFalse(railLeg.getTransshipmentIndicator());

        // Leg 2 — VESSEL
        InttraLeg vesselLeg = schedule.getLegs().get(1);
        assertEquals("9876543", vesselLeg.getTransportID());
        assertEquals("Liner", vesselLeg.getTransportType());
        assertEquals("HAPAG EXPRESS", vesselLeg.getTransportName());
        assertTrue(vesselLeg.getTransshipmentIndicator());
    }

    // -------------------------------------------------------------------------
    // Missing carrierExportVoyageNumber → conveyanceNumber = TBD
    // -------------------------------------------------------------------------
    @Test
    void testCreateInttraSchedules_MissingExportVoyageNumber() {
        String json = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-01-15T10:00:00-05:00\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-01-25T14:00:00+01:00\"}," +
                "\"cutOffTimes\":[]," +
                "\"legs\":[{\"sequenceNumber\":1," +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-01-15T10:00:00-05:00\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-01-25T14:00:00+01:00\"}," +
                // No carrierExportVoyageNumber in servicePartners
                "\"transport\":{\"modeOfTransport\":\"VESSEL\",\"servicePartners\":[{\"carrierServiceCode\":\"AL1\"}],\"vessel\":{\"vesselIMONumber\":\"9876543\",\"name\":\"HAPAG EXPRESS\"}}" +
                "}]}]";

        ExternalAPIResponse response = ExternalAPIResponse.builder().carrierAPIResponse(json).build();
        Set<InttraSchedule> schedules = mapper.createInttraSchedules(response);

        InttraSchedule schedule = schedules.iterator().next();
        assertEquals("TBD", schedule.getVoyageNumber());
        assertEquals("TBD", schedule.getLegs().get(0).getConveyanceNumber());
    }

    // -------------------------------------------------------------------------
    // UTC date format (Z suffix)
    // -------------------------------------------------------------------------
    @Test
    void testCreateInttraSchedules_UTCDateFormat() {
        String json = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-01-15T10:00:00Z\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-01-25T14:00:00Z\"}," +
                "\"cutOffTimes\":[]," +
                "\"legs\":[{\"sequenceNumber\":1," +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-01-15T10:00:00Z\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-01-25T14:00:00Z\"}," +
                vesselTransport("HAPAG EXPRESS", "9876543", "AL1", "234N") +
                "}]}]";

        ExternalAPIResponse response = ExternalAPIResponse.builder().carrierAPIResponse(json).build();
        Set<InttraSchedule> schedules = mapper.createInttraSchedules(response);

        assertEquals(1, schedules.size());
        InttraSchedule schedule = schedules.iterator().next();
        assertEquals(LocalDateTime.of(2026, 1, 15, 10, 0, 0), schedule.getOriginDepartureDate());
        assertEquals(LocalDateTime.of(2026, 1, 25, 14, 0, 0), schedule.getDestinationArrivalDate());
    }

    // -------------------------------------------------------------------------
    // All cutoff types with proper nested JSON
    // -------------------------------------------------------------------------
    @Test
    void testCreateInttraSchedules_AllCutoffTypes() {
        String json = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-02-23T02:00:00-05:00\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-03-05T14:00:00+01:00\"}," +
                "\"cutOffTimes\":[" +
                "{\"cutOffDateTimeCode\":\"FCO\",\"cutOffDateTime\":\"2026-02-19T16:00:00-05:00\"}," +
                "{\"cutOffDateTimeCode\":\"DCO\",\"cutOffDateTime\":\"2026-02-18T17:00:00-05:00\"}," +
                "{\"cutOffDateTimeCode\":\"DGC\",\"cutOffDateTime\":\"2026-02-19T14:00:00-05:00\"}," +
                "{\"cutOffDateTimeCode\":\"VCO\",\"cutOffDateTime\":\"2026-02-19T12:00:00-05:00\"}," +
                "{\"cutOffDateTimeCode\":\"RCO\",\"cutOffDateTime\":\"2026-02-19T10:00:00-05:00\"}" +
                "]," +
                "\"legs\":[{\"sequenceNumber\":1," +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-02-23T02:00:00-05:00\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-03-05T14:00:00+01:00\"}," +
                vesselTransport("HAPAG EXPRESS", "9876543", "AL1", "234N") +
                "}]}]";

        ExternalAPIResponse response = ExternalAPIResponse.builder().carrierAPIResponse(json).build();
        Set<InttraSchedule> schedules = mapper.createInttraSchedules(response);

        InttraSchedule schedule = schedules.iterator().next();
        assertEquals(LocalDateTime.of(2026, 2, 19, 16, 0, 0), schedule.getTerminalCutoff());
        assertEquals(LocalDateTime.of(2026, 2, 18, 17, 0, 0), schedule.getSiCutoff());
        assertEquals(LocalDateTime.of(2026, 2, 19, 14, 0, 0), schedule.getHazBkCutoff());
        assertEquals(LocalDateTime.of(2026, 2, 19, 12, 0, 0), schedule.getVgmCutoff());
        assertEquals(LocalDateTime.of(2026, 2, 19, 10, 0, 0), schedule.getReeferCutoff());
    }

    // -------------------------------------------------------------------------
    // Empty/null response → empty set
    // -------------------------------------------------------------------------
    @Test
    void testCreateInttraSchedules_EmptyArray() {
        ExternalAPIResponse response = ExternalAPIResponse.builder().carrierAPIResponse("[]").build();
        Set<InttraSchedule> schedules = mapper.createInttraSchedules(response);
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
    }

    // -------------------------------------------------------------------------
    // Missing UNLOC in legs → schedule is skipped
    // -------------------------------------------------------------------------
    @Test
    void testCreateInttraSchedules_MissingUnlocInLegs() {
        String json = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-01-15T10:00:00-05:00\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-01-25T14:00:00+01:00\"}," +
                "\"cutOffTimes\":[]," +
                "\"legs\":[{\"sequenceNumber\":1," +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"\"},\"dateTime\":\"2026-01-15T10:00:00-05:00\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-01-25T14:00:00+01:00\"}," +
                vesselTransport("HAPAG EXPRESS", "9876543", "AL1", "234N") +
                "}]}]";

        ExternalAPIResponse response = ExternalAPIResponse.builder().carrierAPIResponse(json).build();
        Set<InttraSchedule> schedules = mapper.createInttraSchedules(response);
        assertNotNull(schedules);
        assertTrue(schedules.isEmpty());
    }

    // -------------------------------------------------------------------------
    // Origin/destination come from placeOfReceipt/placeOfDelivery, not legs
    // -------------------------------------------------------------------------
    @Test
    void testCreateInttraSchedules_OriginDestinationFromPlaceOfReceiptDelivery() {
        // placeOfReceipt/placeOfDelivery differ from leg departure/arrival
        String json = "[{" +
                "\"placeOfReceipt\":{\"location\":{\"UNLocationCode\":\"USCHI\"},\"dateTime\":\"2026-01-10T08:00:00-06:00\"}," +
                "\"placeOfDelivery\":{\"location\":{\"UNLocationCode\":\"AUMEL\"},\"dateTime\":\"2026-02-15T07:00:00+10:00\"}," +
                "\"cutOffTimes\":[]," +
                "\"legs\":[{\"sequenceNumber\":1," +
                "\"departure\":{\"location\":{\"UNLocationCode\":\"USNYC\"},\"dateTime\":\"2026-01-13T10:00:00-05:00\"}," +
                "\"arrival\":{\"location\":{\"UNLocationCode\":\"DEHAM\"},\"dateTime\":\"2026-01-25T14:00:00+01:00\"}," +
                vesselTransport("HAPAG EXPRESS", "9876543", "AL1", "234N") +
                "}]}]";

        ExternalAPIResponse response = ExternalAPIResponse.builder().carrierAPIResponse(json).build();
        Set<InttraSchedule> schedules = mapper.createInttraSchedules(response);

        InttraSchedule schedule = schedules.iterator().next();
        // Origin/destination from placeOfReceipt/placeOfDelivery, NOT from legs
        assertEquals("USCHI", schedule.getOriginUnloc());
        assertEquals("AUMEL", schedule.getDestinationUnloc());
        assertEquals(LocalDateTime.of(2026, 1, 10, 8, 0, 0), schedule.getOriginDepartureDate());
        assertEquals(LocalDateTime.of(2026, 2, 15, 7, 0, 0), schedule.getDestinationArrivalDate());

        // Legs still have their own departure/arrival
        InttraLeg leg = schedule.getLegs().get(0);
        assertEquals("USNYC", leg.getDepartureUnloc());
        assertEquals("DEHAM", leg.getArrivalUnloc());
    }
}
