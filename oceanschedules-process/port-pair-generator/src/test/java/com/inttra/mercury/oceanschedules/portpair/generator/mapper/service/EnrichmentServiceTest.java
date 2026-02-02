package com.inttra.mercury.oceanschedules.portpair.generator.mapper.service;

import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.country.CountryClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.common.model.InttraLeg;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.PortType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link EnrichmentService}.
 * Tests schedule enrichment logic with carrier, geography, and location data.
 */
class EnrichmentServiceTest {

    @Mock
    private NetworkParticipantClient mockParticipantClient;

    @Mock
    private GeographyClient mockGeographyClient;

    @Mock
    private CountryClient mockCountryClient;

    private EnrichmentService enrichmentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        enrichmentService = new EnrichmentService(mockParticipantClient, mockGeographyClient, mockCountryClient);
    }

    @Test
    void testConstructor() {
        assertNotNull(enrichmentService, "EnrichmentService should be instantiated");
    }

    @Test
    void testEnrichInttraSchedule_DirectSchedule() {
        // Given: direct schedule (no legs or single leg)
        InttraSchedule schedule = createBasicSchedule("MAEU");
        setupMockCarrier("MAEU", "Maersk Line", 123);
        setupMockGeography("USNYC", "New York", "New York", "United States", 1001);
        setupMockGeography("GBLON", "London", "England", "United Kingdom", 1002);

        // When: enriching schedule
        enrichmentService.enrichInttraSchedule(schedule);

        // Then: schedule should be enriched
        assertEquals("Maersk Line", schedule.getCarrierName());
        assertEquals(123, schedule.getCarrierId());
        assertEquals("New York", schedule.getOriginCityName());
        assertEquals("United States", schedule.getOriginCountry());
        assertEquals("London", schedule.getDestinationCityName());
        assertEquals("United Kingdom", schedule.getDestinationCountry());
        assertNull(schedule.getScheduleType(), "Schedule type should be null for schedule without legs");
        assertEquals(PortType.PLACE_OF_RECEIPT, schedule.getOriginPortType());
        assertEquals(PortType.PLACE_OF_DELIVERY, schedule.getDestinationPortType());
        assertNotNull(schedule.getCreatedDate());
        assertNotNull(schedule.getHashString());
    }

    @Test
    void testEnrichInttraSchedule_TransshipmentSchedule() {
        // Given: transshipment schedule with multiple legs
        InttraSchedule schedule = createBasicSchedule("MSCU");
        schedule.setOriginUnloc("USNYC");
        schedule.setDestinationUnloc("DEHAM");
        
        // Create legs with known port codes
        List<InttraLeg> legs = new ArrayList<>();
        legs.add(createLeg(1, "USNYC", "GBLON", "Liner"));
        legs.add(createLeg(2, "GBLON", "NLRTM", "Liner"));
        legs.add(createLeg(3, "NLRTM", "DEHAM", "Liner"));
        schedule.setLegs(legs);
        
        setupMockCarrier("MSCU", "MSC", 456);
        setupMockGeography("USNYC", "New York", "New York", "United States", 1001);
        setupMockGeography("GBLON", "London", "England", "United Kingdom", 1002);
        setupMockGeography("NLRTM", "Rotterdam", "Zuid-Holland", "Netherlands", 1003);
        setupMockGeography("DEHAM", "Hamburg", "Hamburg", "Germany", 1004);

        // When: enriching schedule
        enrichmentService.enrichInttraSchedule(schedule);

        // Then: should be transshipment type
        assertEquals("transshipment", schedule.getScheduleType());
        assertNotNull(schedule.getLegs());
        assertEquals(3, schedule.getLegs().size());
        assertNotNull(schedule.getTotalDuration());
    }

    @Test
    void testEnrichInttraSchedule_InvalidScac() {
        // Given: schedule with invalid SCAC
        InttraSchedule schedule = createBasicSchedule("UNKN");
        when(mockParticipantClient.getByScacCode("UNKN")).thenReturn(Optional.empty());

        // When & Then: should throw exception
        assertThrows(IllegalArgumentException.class, () -> {
            enrichmentService.enrichInttraSchedule(schedule);
        });
    }

    @Test
    void testEnrichInttraSchedule_InvalidOriginLocation() {
        // Given: schedule with invalid origin location
        InttraSchedule schedule = createBasicSchedule("MAEU");
        setupMockCarrier("MAEU", "Maersk Line", 123);
        when(mockGeographyClient.getByLocationCode("USNYC")).thenReturn(Optional.empty());
        setupMockGeography("GBLON", "London", "England", "United Kingdom", 1002);

        // When & Then: should throw exception
        assertThrows(IllegalArgumentException.class, () -> {
            enrichmentService.enrichInttraSchedule(schedule);
        });
    }

    @Test
    void testEnrichInttraSchedule_InvalidDestinationLocation() {
        // Given: schedule with invalid destination location
        InttraSchedule schedule = createBasicSchedule("MAEU");
        setupMockCarrier("MAEU", "Maersk Line", 123);
        setupMockGeography("USNYC", "New York", "New York", "United States", 1001);
        when(mockGeographyClient.getByLocationCode("GBLON")).thenReturn(Optional.empty());

        // When & Then: should throw exception
        assertThrows(IllegalArgumentException.class, () -> {
            enrichmentService.enrichInttraSchedule(schedule);
        });
    }

    @Test
    void testEnrichInttraSchedule_PortOfLoadAndDischarge() {
        // Given: schedule with legs where origin/dest match first/last liner leg
        InttraSchedule schedule = createBasicSchedule("MAEU");
        schedule.setOriginUnloc("USNYC");
        schedule.setDestinationUnloc("GBLON");
        
        List<InttraLeg> legs = new ArrayList<>();
        InttraLeg leg1 = createLeg(1, "USNYC", "SGSIN", "Liner");
        InttraLeg leg2 = createLeg(2, "SGSIN", "GBLON", "Liner");
        legs.add(leg1);
        legs.add(leg2);
        schedule.setLegs(legs);
        
        setupMockCarrier("MAEU", "Maersk Line", 123);
        setupMockGeography("USNYC", "New York", "New York", "United States", 1001);
        setupMockGeography("GBLON", "London", "England", "United Kingdom", 1002);
        setupMockGeography("SGSIN", "Singapore", "Singapore", "Singapore", 1003);

        // When: enriching schedule
        enrichmentService.enrichInttraSchedule(schedule);

        // Then: should be port of load/discharge
        assertEquals(PortType.PORT_OF_LOAD, schedule.getOriginPortType());
        assertEquals(PortType.PORT_OF_DISCHARGE, schedule.getDestinationPortType());
    }

    @Test
    void testEnrichInttraSchedule_PlaceOfReceiptAndDelivery() {
        // Given: schedule with legs where origin/dest don't match first/last liner leg
        InttraSchedule schedule = createBasicSchedule("MAEU");
        schedule.setOriginUnloc("USNYC");
        schedule.setDestinationUnloc("GBLON");
        
        List<InttraLeg> legs = new ArrayList<>();
        InttraLeg leg1 = createLeg(1, "USLAX", "SGSIN", "Liner");
        InttraLeg leg2 = createLeg(2, "SGSIN", "DEHAM", "Liner");
        legs.add(leg1);
        legs.add(leg2);
        schedule.setLegs(legs);
        
        setupMockCarrier("MAEU", "Maersk Line", 123);
        setupAllMockGeographies();

        // When: enriching schedule
        enrichmentService.enrichInttraSchedule(schedule);

        // Then: should be place of receipt/delivery
        assertEquals(PortType.PLACE_OF_RECEIPT, schedule.getOriginPortType());
        assertEquals(PortType.PLACE_OF_DELIVERY, schedule.getDestinationPortType());
    }

    @Test
    void testEnrichInttraSchedule_SingleLegSchedule() {
        // Given: schedule with single leg (should become direct)
        InttraSchedule schedule = createBasicSchedule("MAEU");
        List<InttraLeg> legs = createLegs(1);
        schedule.setLegs(legs);
        
        setupMockCarrier("MAEU", "Maersk Line", 123);
        setupMockGeography("USNYC", "New York", "New York", "United States", 1001);
        setupMockGeography("GBLON", "London", "England", "United Kingdom", 1002);

        // When: enriching schedule
        enrichmentService.enrichInttraSchedule(schedule);

        // Then: legs should be removed and type should be direct
        assertNull(schedule.getLegs());
        assertEquals("direct", schedule.getScheduleType());
    }

    @Test
    void testTrimSpaces_AllFields() {
        // Given: schedule with spaces in all trimmable fields
        InttraSchedule schedule = createBasicSchedule("MAEU");
        schedule.setVesselName("  Test Vessel  ");
        schedule.setVoyageNumber("  V001  ");
        schedule.setServiceName("  Service1  ");
        schedule.setOriginUnloc("USNYC");
        schedule.setDestinationUnloc("GBLON");
        schedule.setOriginTerminal("  Terminal 1  ");
        schedule.setDestinationTerminal("  Terminal 2  ");

        setupMockCarrier("MAEU", "Maersk Line", 123);
        setupMockGeography("USNYC", "New York", "New York", "United States", 1001);
        setupMockGeography("GBLON", "London", "England", "United Kingdom", 1002);

        // When: enriching schedule (which calls trimSpaces)
        enrichmentService.enrichInttraSchedule(schedule);

        // Then: all fields should be trimmed
        assertEquals("Test Vessel", schedule.getVesselName());
        assertEquals("V001", schedule.getVoyageNumber());
        assertEquals("Service1", schedule.getServiceName());
        assertEquals("USNYC", schedule.getOriginUnloc());
        assertEquals("GBLON", schedule.getDestinationUnloc());
        assertEquals("Terminal 1", schedule.getOriginTerminal());
        assertEquals("Terminal 2", schedule.getDestinationTerminal());
    }

    @Test
    void testTrimSpaces_LegsFields() {
        // Given: schedule with legs containing spaces
        InttraSchedule schedule = createBasicSchedule("MAEU");
        schedule.setOriginUnloc("USNYC");
        schedule.setDestinationUnloc("DEHAM");
        List<InttraLeg> legs = new ArrayList<>();
        InttraLeg leg = createLeg(1, "USNYC", "GBLON", "Liner");
        leg.setTransportName("  Vessel Name  ");
        leg.setConveyanceNumber("  V001  ");
        leg.setServiceName("  Service1  ");
        leg.setDepartureUnloc("USNYC");
        leg.setArrivalUnloc("GBLON");
        leg.setDepartureTerminal("  Term1  ");
        leg.setArrivalTerminal("  Term2  ");
        legs.add(leg);
        legs.add(createLeg(2, "GBLON", "DEHAM", "Liner"));
        schedule.setLegs(legs);
        
        setupMockCarrier("MAEU", "Maersk Line", 123);
        setupMockGeography("USNYC", "New York", "New York", "United States", 1001);
        setupMockGeography("GBLON", "London", "England", "United Kingdom", 1002);
        setupMockGeography("DEHAM", "Hamburg", "Hamburg", "Germany", 1003);

        // When: enriching schedule
        enrichmentService.enrichInttraSchedule(schedule);

        // Then: leg fields should be trimmed
        InttraLeg enrichedLeg = schedule.getLegs().get(0);
        assertEquals("Vessel Name", enrichedLeg.getTransportName());
        assertEquals("V001", enrichedLeg.getConveyanceNumber());
        assertEquals("Service1", enrichedLeg.getServiceName());
        assertEquals("USNYC", enrichedLeg.getDepartureUnloc());
        assertEquals("GBLON", enrichedLeg.getArrivalUnloc());
        assertEquals("Term1", enrichedLeg.getDepartureTerminal());
        assertEquals("Term2", enrichedLeg.getArrivalTerminal());
    }

    @Test
    void testTrimSpaces_NullValues() {
        // Given: schedule with null values
        InttraSchedule schedule = createBasicSchedule("MAEU");
        schedule.setVesselName(null);
        schedule.setVoyageNumber(null);
        schedule.setServiceName(null);
        
        setupMockCarrier("MAEU", "Maersk Line", 123);
        setupMockGeography("USNYC", "New York", "New York", "United States", 1001);
        setupMockGeography("GBLON", "London", "England", "United Kingdom", 1002);

        // When & Then: should not throw NPE
        assertDoesNotThrow(() -> {
            enrichmentService.enrichInttraSchedule(schedule);
        });
    }

    @Test
    void testEnrichInttraSchedule_ScheduleIdGeneration() {
        // Given: two identical schedules
        InttraSchedule schedule1 = createBasicSchedule("MAEU");
        InttraSchedule schedule2 = createBasicSchedule("MAEU");
        
        setupMockCarrier("MAEU", "Maersk Line", 123);
        setupMockGeography("USNYC", "New York", "New York", "United States", 1001);
        setupMockGeography("GBLON", "London", "England", "United Kingdom", 1002);

        // When: enriching both schedules
        enrichmentService.enrichInttraSchedule(schedule1);
        enrichmentService.enrichInttraSchedule(schedule2);

        // Then: should have same hash and schedule ID
        assertEquals(schedule1.getHashString(), schedule2.getHashString());
        assertEquals(schedule1.getShortenedScheduleId(), schedule2.getShortenedScheduleId());
        assertNotNull(schedule1.getHashString());
        assertTrue(schedule1.getShortenedScheduleId() > 0);
    }

    @Test
    void testEnrichInttraSchedule_DurationCalculation() {
        // Given: schedule with specific dates
        InttraSchedule schedule = createBasicSchedule("MAEU");
        LocalDateTime departure = LocalDateTime.of(2024, 1, 1, 10, 0);
        LocalDateTime arrival = LocalDateTime.of(2024, 1, 8, 14, 0);
        schedule.setOriginDepartureDate(departure);
        schedule.setDestinationArrivalDate(arrival);
        
        setupMockCarrier("MAEU", "Maersk Line", 123);
        setupMockGeography("USNYC", "New York", "New York", "United States", 1001);
        setupMockGeography("GBLON", "London", "England", "United Kingdom", 1002);

        // When: enriching schedule
        enrichmentService.enrichInttraSchedule(schedule);

        // Then: should calculate duration
        assertNotNull(schedule.getTotalDuration());
        assertTrue(schedule.getTotalDuration() >= 7);
    }

    @Test
    void testEnrichInttraSchedule_LegDurationCalculation() {
        // Given: schedule with legs with specific dates
        InttraSchedule schedule = createBasicSchedule("MAEU");
        List<InttraLeg> legs = new ArrayList<>();
        InttraLeg leg = createLeg(1, "USNYC", "SGSIN", "Liner");
        leg.setDepartureDepartureDate(LocalDateTime.of(2024, 1, 1, 10, 0));
        leg.setArrivalArrivalDate(LocalDateTime.of(2024, 1, 5, 14, 0));
        legs.add(leg);
        legs.add(createLeg(2, "SGSIN", "GBLON", "Liner"));
        schedule.setLegs(legs);
        
        setupMockCarrier("MAEU", "Maersk Line", 123);
        setupAllMockGeographies();

        // When: enriching schedule
        enrichmentService.enrichInttraSchedule(schedule);

        // Then: leg should have duration calculated
        assertNotNull(schedule.getLegs().get(0).getTransitDuration());
        assertTrue(schedule.getLegs().get(0).getTransitDuration() >= 4);
    }

    // Helper methods

    private InttraSchedule createBasicSchedule(String scac) {
        InttraSchedule schedule = new InttraSchedule();
        schedule.setScac(scac);
        schedule.setVesselName("Test Vessel");
        schedule.setVoyageNumber("V001");
        schedule.setOriginUnloc("USNYC");
        schedule.setDestinationUnloc("GBLON");
        schedule.setOriginDepartureDate(LocalDateTime.now());
        schedule.setDestinationArrivalDate(LocalDateTime.now().plusDays(7));
        return schedule;
    }

    private List<InttraLeg> createLegs(int count) {
        List<InttraLeg> legs = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            legs.add(createLeg(i, "PORT" + i, "PORT" + (i + 1), "Liner"));
        }
        return legs;
    }

    private InttraLeg createLeg(int sequence, String departureUnloc, String arrivalUnloc, String transportType) {
        InttraLeg leg = new InttraLeg();
        leg.setSequence(sequence);
        leg.setDepartureUnloc(departureUnloc);
        leg.setArrivalUnloc(arrivalUnloc);
        leg.setTransportType(transportType);
        leg.setDepartureDepartureDate(LocalDateTime.now());
        leg.setArrivalArrivalDate(LocalDateTime.now().plusDays(3));
        return leg;
    }

    private void setupMockCarrier(String scac, String name, int carrierId) {
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(1000);
        participant.setName(name);
        com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.Identifier identifier = new com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.Identifier();
        identifier.setType("carrierId");
        identifier.setValue(String.valueOf(carrierId));
        participant.setIdentifier(java.util.Collections.singletonList(identifier));
        when(mockParticipantClient.getByScacCode(scac)).thenReturn(Optional.of(participant));
    }

    private void setupMockGeography(String locationCode, String locationName, String subdivision, String country, int locationId) {
        Geography geography = new Geography();
        geography.setUnLocode(locationCode);
        geography.setLocationName(locationName);
        geography.setSubdivisionName(subdivision);
        geography.setCountryName(country);
        geography.setLocationId(locationId);
        when(mockGeographyClient.getByLocationCode(locationCode)).thenReturn(Optional.of(geography));
    }

    private void setupAllMockGeographies() {
        setupMockGeography("USNYC", "New York", "New York", "United States", 1001);
        setupMockGeography("GBLON", "London", "England", "United Kingdom", 1002);
        setupMockGeography("SGSIN", "Singapore", "Singapore", "Singapore", 1003);
        setupMockGeography("USLAX", "Los Angeles", "California", "United States", 1004);
        setupMockGeography("DEHAM", "Hamburg", "Hamburg", "Germany", 1005);
        setupMockGeography("PORT1", "Port1", "Sub1", "Country1", 1006);
        setupMockGeography("PORT2", "Port2", "Sub2", "Country2", 1007);
        setupMockGeography("PORT3", "Port3", "Sub3", "Country3", 1008);
        setupMockGeography("PORT4", "Port4", "Sub4", "Country4", 1009);
    }
}
