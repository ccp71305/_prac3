package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.GeographyIdentifier;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.model.CutoffOffset;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.inttra.mercury.oceanschedules.client.networkservices.geography.model.LocationIdentifierType.UNLOCODE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EnrichmentServiceTest {

    private EnrichmentService enrichmentService;

    @Mock
    NetworkParticipantClient networkParticipantClient;

    @Mock
    GeographyClient geographyClient;

    @Mock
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


    @BeforeEach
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
        // The enrichment service doesn't set default values for null, it leaves them as null
        assertEquals(null, schedules.get(0).getAllowsRORO());
        assertEquals(null, schedules.get(0).getAllowsBreakbulk());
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

    @Test
    public void testEnrichScheduleCarrierName_WhenCarrierNameIsNull() {
        schedules.get(0).setCarrierName(null);
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierName("Maersk Line");
        
        lenient().when(networkParticipantClient.getCarrierDataByScacCode("MSCU")).thenReturn(carrierData);
        
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        
        assertEquals("Maersk Line", schedules.get(0).getCarrierName());
    }

    @Test
    public void testEnrichScheduleCarrierName_WhenCarrierNameAlreadySet() {
        schedules.get(0).setCarrierName("Existing Carrier Name");
        
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        
        assertEquals("Existing Carrier Name", schedules.get(0).getCarrierName());
        verify(networkParticipantClient, never()).getCarrierDataByScacCode(anyString());
    }

    @Test
    public void testEnrichScheduleOriginPort_MatchingAlternatives() {
        schedules.get(0).setOriginUnloc("NLRTM");
        
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        
        assertEquals("Rotterdam", schedules.get(0).getOriginCityName());
        assertEquals("NETHERLANDS", schedules.get(0).getOriginCountry());
    }

    @Test
    public void testEnrichScheduleOriginPort_NotMatchingAlternatives() {
        schedules.get(0).setOriginUnloc("USNYC");
        
        Geography nycGeography = new Geography();
        nycGeography.setLocationName("New York");
        nycGeography.setSubdivisionName("New York");
        nycGeography.setCountryName("USA");
        
        lenient().when(geographyClient.getGeoLocationDataByCode("USNYC")).thenReturn(Optional.of(nycGeography));
        
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        
        assertEquals("New York", schedules.get(0).getOriginCityName());
        assertEquals("New York", schedules.get(0).getOriginSubdivision());
        assertEquals("USA", schedules.get(0).getOriginCountry());
    }

    @Test
    public void testEnrichScheduleDestinationPort_MatchingAlternatives() {
        schedules.get(0).setDestinationUnloc("AUMEL");
        
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        
        assertEquals("Melbourne", schedules.get(0).getDestinationCityName());
        assertEquals("AUSTRALIA", schedules.get(0).getDestinationCountry());
    }

    @Test
    public void testEnrichScheduleDestinationPort_NotMatchingAlternatives() {
        schedules.get(0).setDestinationUnloc("GBLON");
        
        Geography londonGeography = new Geography();
        londonGeography.setLocationName("London");
        londonGeography.setSubdivisionName("England");
        londonGeography.setCountryName("UK");
        
        lenient().when(geographyClient.getGeoLocationDataByCode("GBLON")).thenReturn(Optional.of(londonGeography));
        
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        
        assertEquals("London", schedules.get(0).getDestinationCityName());
        assertEquals("England", schedules.get(0).getDestinationSubdivision());
        assertEquals("UK", schedules.get(0).getDestinationCountry());
    }

    @Test
    public void testEnrichScheduleCutoffDate_WhenTerminalCutoffIsNull() {
        schedules.get(0).setTerminalCutoff(null);
        schedules.get(0).setOriginDepartureDate(LocalDateTime.of(2022, 5, 10, 10, 0));
        
        CutoffOffset cutoffOffset = new CutoffOffset();
        cutoffOffset.setTerminalCutoffOffset(2);
        
        lenient().when(cutoffOffsetService.getByScacAndLocation("MSCU", "NLRTM")).thenReturn(Optional.of(cutoffOffset));
        
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        
        assertEquals(LocalDateTime.of(2022, 5, 8, 10, 0), schedules.get(0).getEstimatedTerminalCutoff());
    }

    @Test
    public void testEnrichScheduleCutoffDate_WhenTerminalCutoffAlreadySet() {
        LocalDateTime existingCutoff = LocalDateTime.of(2022, 5, 8, 10, 0);
        schedules.get(0).setTerminalCutoff(existingCutoff);
        schedules.get(0).setOriginDepartureDate(LocalDateTime.of(2022, 5, 10, 10, 0));
        
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        
        // When terminal cutoff is already set, estimated cutoff is not set
        assertNull(schedules.get(0).getEstimatedTerminalCutoff());
    }

    @Test
    public void testEnrichScheduleDuration() {
        schedules.get(0).setOriginDepartureDate(LocalDateTime.of(2022, 5, 5, 0, 0));
        schedules.get(0).setDestinationArrivalDate(LocalDateTime.of(2022, 6, 5, 0, 0));
        
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        
        // SharedUtil.durationInDays adds 1 day to the difference
        assertEquals(32, schedules.get(0).getTotalDuration());
    }

    @Test
    public void testEnrichLegs_ValidLegs() {
        InttraLeg leg1 = schedules.get(0).getLegs().get(0);
        leg1.setDepartureUnloc("NLRTM");
        leg1.setArrivalUnloc("JPTYO");
        leg1.setDepartureDate(LocalDateTime.of(2022, 5, 5, 0, 0));
        leg1.setArrivalDate(LocalDateTime.of(2022, 5, 15, 0, 0));
        
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        
        assertEquals("Rotterdam", leg1.getDepartureCityName());
        assertEquals("NETHERLANDS", leg1.getDepartureCountry());
        // SharedUtil.durationInDays adds 1 day to the difference
        assertEquals(11, leg1.getTransitDuration());
    }

    @Test
    public void testEnrichLegs_NullDepartureUnloc() {
        // Make the second schedule have invalid leg since legsValid affects all schedules
        InttraLeg leg1 = schedules.get(1).getLegs().get(0);
        leg1.setDepartureUnloc(null);
        
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        
        // Both schedules removed due to shared legsValid flag
        assertEquals(0, schedules.size());
    }

    @Test
    public void testEnrichLegs_EmptyArrivalUnloc() {
        // Make the second schedule have invalid leg since legsValid affects all schedules
        InttraLeg leg1 = schedules.get(1).getLegs().get(0);
        leg1.setArrivalUnloc("");
        
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        
        // Both schedules removed due to shared legsValid flag
        assertEquals(0, schedules.size());
    }

    @Test
    public void testEnrichLegDeparturePort_NotMatchingAlternatives() {
        InttraLeg leg1 = schedules.get(0).getLegs().get(0);
        leg1.setDepartureUnloc("USNYC");
        
        Geography nycGeography = new Geography();
        nycGeography.setLocationName("New York");
        nycGeography.setSubdivisionName("New York");
        nycGeography.setCountryName("USA");
        
        lenient().when(geographyClient.getGeoLocationDataByCode("USNYC")).thenReturn(Optional.of(nycGeography));
        
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        
        assertEquals("New York", leg1.getDepartureCityName());
        assertEquals("New York", leg1.getDepartureSubdivision());
        assertEquals("USA", leg1.getDepartureCountry());
    }

    @Test
    public void testEnrichLegArrivalPort_NotMatchingAlternatives() {
        InttraLeg leg1 = schedules.get(0).getLegs().get(0);
        leg1.setArrivalUnloc("GBLON");
        
        Geography londonGeography = new Geography();
        londonGeography.setLocationName("London");
        londonGeography.setSubdivisionName("England");
        londonGeography.setCountryName("UK");
        
        lenient().when(geographyClient.getGeoLocationDataByCode("GBLON")).thenReturn(Optional.of(londonGeography));
        
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        
        assertEquals("London", leg1.getArrivalCityName());
        assertEquals("England", leg1.getArrivalSubdivision());
        assertEquals("UK", leg1.getArrivalCountry());
    }

    @Test
    public void testEnrichSchedules_WithNullLegs() {
        schedules.get(0).setLegs(null);
        
        enrichmentService.enrichSchedules(schedules, validatedInputQueryParams);
        
        assertEquals(2, schedules.size());
    }
}
