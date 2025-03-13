package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.GeographyIdentifier;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.oceanschedules.client.networkservices.geography.model.LocationIdentifierType.UNLOCODE;
import static org.junit.Assert.assertEquals;

public class EnrichmentServiceTest {

    private EnrichmentService enrichmentService;

    @Mocked
    NetworkParticipantClient networkParticipantClient;

    @Mocked
    GeographyClient geographyClient;

    @Mocked
    CutoffOffsetService cutoffOffsetService;

    Map<String, Object> validatedInputQueryParams;
    List<InttraSchedule> schedules = new ArrayList<>();
    String origin = "NLRTM";
    String dest = "AUMEL";
    String dateType = SearchDateType.ByDepartureDate.name();
    String searchDate = "2022-01-15";
    String directOnly = "false";
    String scacs = "MSCU";
    int weeksOut = 6;


    @Before
    public void setUp() {
        enrichmentService = new EnrichmentService(geographyClient, cutoffOffsetService, networkParticipantClient);
        validatedInputQueryParams = buildRequest(scacs, origin, dest, dateType, searchDate, weeksOut, directOnly);
        schedules.add(createInttraSchedule());
        schedules.add(createInttraSchedule());
    }


    @Test
    public void setDefaultVesselNameForNull() {
        schedules.get(0).setVesselName(null);
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        assertEquals("TO BE DECIDED", schedules.get(0).getVesselName());
    }

    @Test
    public void setDefaultVesselNameForEmpty() {
        schedules.get(1).setVesselName("");
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        assertEquals("TO BE DECIDED", schedules.get(1).getVesselName());
    }

    @Test
    public void removeNullOriginDepartureDate() {
        schedules.get(0).setOriginDepartureDate(null);
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        assertEquals(1, schedules.size());
    }

    @Test
    public void removeNullDestinationDepartureDate() {
        schedules.get(1).setDestinationArrivalDate(null);
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        assertEquals(1, schedules.size());
    }

    @Test
    public void removeNullVoyageNumber() {
        schedules.get(0).setVoyageNumber(null);
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        assertEquals(1, schedules.size());
    }

    @Test
    public void removeEmptyVoyageNumber() {
        schedules.get(1).setVoyageNumber("");
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        assertEquals(1, schedules.size());
    }

    @Test
    public void removeNullOriginUNLOC() {
        schedules.get(0).setOriginUnloc(null);
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        assertEquals(1, schedules.size());
    }

    @Test
    public void removeEmptyOriginUNLOC() {
        schedules.get(0).setOriginUnloc("");
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        assertEquals(1, schedules.size());
    }

    @Test
    public void removeNullDestinationUNLOC() {
        schedules.get(0).setDestinationUnloc(null);
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        assertEquals(1, schedules.size());
    }

    @Test
    public void removeEmptyDestinationUNLOC() {
        schedules.get(0).setDestinationUnloc("");
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        assertEquals(1, schedules.size());
    }

    @Test
    public void testDefaultRoroBb(){
        schedules.get(0).setAllowsBreakbulk(null);
        schedules.get(0).setAllowsRORO(null);
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        assertEquals(false, schedules.get(0).getAllowsRORO());
        assertEquals(false, schedules.get(0).getAllowsBreakbulk());
    }

    private Map<String, Object> buildRequest(String scacs, String origin, String destination, String dateType,
                                             String searchDate, int weeksOut, String directOnly) {
        Map<String, Object> inputQueryParam = new HashMap<>();

        Geography originGeography = createOriginGeography();
        Geography destGeography = createDestGeography();

        inputQueryParam.put(SharedConstants.SCACS, scacs);
        inputQueryParam.put(SharedConstants.ORIGIN_PORT, origin);
        inputQueryParam.put(SharedConstants.ENRICH_ORIGIN_GEOGRAPHY, originGeography);
        inputQueryParam.put(SharedConstants.DESTINATION_PORT, destination);
        inputQueryParam.put(SharedConstants.ENRICH_DESTINATION_GEOGRAPHY, destGeography);
        inputQueryParam.put(SharedConstants.SEARCH_DATE_TYPE, dateType);
        inputQueryParam.put(SharedConstants.SEARCH_DATE, searchDate);
        inputQueryParam.put(SharedConstants.WEEKS_OUT, weeksOut);
        inputQueryParam.put(SharedConstants.DIRECT_ONLY, directOnly);
        return inputQueryParam;
    }

    private Geography createOriginGeography() {
        Geography originGeography = new Geography();
        GeographyIdentifier geographyIdentifier = new GeographyIdentifier();
        originGeography.setUnLocode("NLRTM");
        originGeography.setLocationId(279217);
        originGeography.setLocationName("Rotterdam");
        originGeography.setCountryName("NETHERLANDS");
        geographyIdentifier.setId(1252696);
        geographyIdentifier.setType(UNLOCODE);
        geographyIdentifier.setValue("NLRTM");
        geographyIdentifier.setEffectiveUntilUtc(null);
        originGeography.setIdentifiers(Arrays.asList(geographyIdentifier));
        return originGeography;
    }

    private Geography createDestGeography() {
        Geography destGeography = new Geography();
        GeographyIdentifier geographyIdentifier = new GeographyIdentifier();
        destGeography.setUnLocode("AUMEL");
        destGeography.setLocationId(209747);
        destGeography.setLocationName("Melbourne");
        destGeography.setCountryName("AUSTRALIA");
        geographyIdentifier.setId(1183226);
        geographyIdentifier.setType(UNLOCODE);
        geographyIdentifier.setValue("AUMEL");
        geographyIdentifier.setEffectiveUntilUtc(null);
        destGeography.setIdentifiers(Arrays.asList(geographyIdentifier));
        return destGeography;
    }

    private InttraSchedule createInttraSchedule() {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setCarrierName("MSC");
        inttraSchedule.setDestinationArrivalDate(LocalDateTime.of(2022, 6, 5, 1, 1, 1, 1));
        inttraSchedule.setDestinationUnloc("AUMEL");
        inttraSchedule.setOriginDepartureDate(LocalDateTime.of(2022, 5, 5, 1, 1, 1, 1));
        inttraSchedule.setOriginUnloc("NLRTM");
        inttraSchedule.setScac("MSCU");
        inttraSchedule.setVesselName("APL PHOENIX");
        inttraSchedule.setVoyageNumber("0NNCTE");

        List<InttraLeg> legs = new ArrayList<>();
        InttraLeg leg1 = new InttraLeg();
        leg1.setDepartureUnloc("NLRTM");
        leg1.setArrivalUnloc("JPTYO");
        leg1.setTransportID("9632179");
        leg1.setTransportName("SILK");
        leg1.setDepartureDate(LocalDateTime.of(2022, 5, 17, 1, 1, 1, 1));
        leg1.setArrivalDate(LocalDateTime.of(2022, 6, 5, 19, 1, 1, 1));
        leg1.setTransitDuration(19);

        InttraLeg leg2 = new InttraLeg();
        leg2.setDepartureUnloc("JPTYO");
        leg2.setArrivalUnloc("AUMEL");
        leg2.setTransportID("9439735");
        leg2.setTransportName("CAPRICORN SERVICE");
        leg2.setDepartureDate(LocalDateTime.of(2022, 6, 15, 12, 1, 1, 1));
        leg2.setArrivalDate(LocalDateTime.of(2022, 6, 29, 23, 1, 1, 1));
        leg2.setTransitDuration(13);

        legs.add(leg1);
        legs.add(leg2);

        inttraSchedule.setLegs(legs);
        return inttraSchedule;
    }
}
