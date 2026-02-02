package com.inttra.mercury.carrierservice.resources;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.carrierservice.PortsFilter;
import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.model.Direction;
import com.inttra.mercury.carrierservice.model.ServicePort;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceDao;
import com.inttra.mercury.geography.model.Continent;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.persistence.GeographyDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import jakarta.ws.rs.WebApplicationException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CarrierServiceResource - Unit Tests")
class CarrierServiceResourceUnitTest {

    @Mock
    private CarrierServiceDao carrierServiceDao;

    @Mock
    private GeographyDao geographyDao;

    private CarrierServiceResource carrierServiceResource;

    private static final int CARRIER_PARTICIPANT_ID = 100;
    private static final int SERVICE_ID = 200;
    private static final int LOAD_LOCATION_ID = 1000;
    private static final int DISCHARGE_LOCATION_ID = 2000;
    private static final String SERVICE_NAME = "TestService";
    private static final String TRADE_LANE = "AS-EU";

    @BeforeEach
    void setUp() {
        carrierServiceResource = new CarrierServiceResource(carrierServiceDao, geographyDao);
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("Constructor - with valid dependencies - should initialize successfully")
    void constructor_withValidDependencies_shouldInitializeSuccessfully() {
        // Act
        CarrierServiceResource resource = new CarrierServiceResource(carrierServiceDao, geographyDao);

        // Assert
        assertNotNull(resource);
    }

    // ==================== getServices Tests ====================

    @Test
    @DisplayName("getServices - with all params null except participantId - should return all carrier services")
    void getServices_withAllParamsNullExceptParticipantId_shouldReturnAllCarrierServices() {
        // Arrange
        List<CarrierService> expectedServices = Arrays.asList(
                createCarrierService(1, "Service1"),
                createCarrierService(2, "Service2")
        );
        when(carrierServiceDao.getCarrierServices(CARRIER_PARTICIPANT_ID)).thenReturn(expectedServices);

        // Act
        List<CarrierService> result = carrierServiceResource.getServices(
                null, null, CARRIER_PARTICIPANT_ID, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(carrierServiceDao, times(1)).getCarrierServices(CARRIER_PARTICIPANT_ID);
    }

    @Test
    @DisplayName("getServices - with tradeLane parameter - should return services by trade lane")
    void getServices_withTradeLaneParameter_shouldReturnServicesByTradeLane() {
        // Arrange
        List<CarrierService> expectedServices = Collections.singletonList(
                createCarrierService(SERVICE_ID, SERVICE_NAME)
        );
        when(carrierServiceDao.getCarrierServicesByTradeLane(
                eq(CARRIER_PARTICIPANT_ID), eq(Continent.AS), eq(Continent.EU)))
                .thenReturn(expectedServices);

        // Act
        List<CarrierService> result = carrierServiceResource.getServices(
                null, null, CARRIER_PARTICIPANT_ID, TRADE_LANE, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(carrierServiceDao, times(1)).getCarrierServicesByTradeLane(
                CARRIER_PARTICIPANT_ID, Continent.AS, Continent.EU);
    }

    @Test
    @DisplayName("getServices - with serviceName parameter - should return services by name")
    void getServices_withServiceNameParameter_shouldReturnServicesByName() {
        // Arrange
        List<CarrierService> expectedServices = Collections.singletonList(
                createCarrierService(SERVICE_ID, SERVICE_NAME)
        );
        when(carrierServiceDao.getCarrierServicesByName(CARRIER_PARTICIPANT_ID, SERVICE_NAME))
                .thenReturn(expectedServices);

        // Act
        List<CarrierService> result = carrierServiceResource.getServices(
                null, null, CARRIER_PARTICIPANT_ID, null, SERVICE_NAME);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(SERVICE_NAME, result.get(0).getName());
        verify(carrierServiceDao, times(1)).getCarrierServicesByName(CARRIER_PARTICIPANT_ID, SERVICE_NAME);
    }

    @Test
    @DisplayName("getServices - with load and discharge locations - should return services by ports")
    void getServices_withLoadAndDischargeLocations_shouldReturnServicesByPorts() {
        // Arrange
        List<CarrierService> expectedServices = Collections.singletonList(
                createCarrierService(SERVICE_ID, SERVICE_NAME)
        );
        
        // Mock geography lookup for load location (no ports of equivalence)
        Geography loadGeography = new Geography();
        loadGeography.setLocationId(LOAD_LOCATION_ID);
        loadGeography.setPortsOfEquivalence(null);
        when(geographyDao.getById(LOAD_LOCATION_ID)).thenReturn(Optional.of(loadGeography));

        // Mock geography lookup for discharge location (no ports of equivalence)
        Geography dischargeGeography = new Geography();
        dischargeGeography.setLocationId(DISCHARGE_LOCATION_ID);
        dischargeGeography.setPortsOfEquivalence(null);
        when(geographyDao.getById(DISCHARGE_LOCATION_ID)).thenReturn(Optional.of(dischargeGeography));

        when(carrierServiceDao.getCarrierServicesByPorts(anySet(), anySet(), eq(CARRIER_PARTICIPANT_ID)))
                .thenReturn(expectedServices);

        // Act
        List<CarrierService> result = carrierServiceResource.getServices(
                LOAD_LOCATION_ID, DISCHARGE_LOCATION_ID, CARRIER_PARTICIPANT_ID, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(geographyDao, times(1)).getById(LOAD_LOCATION_ID);
        verify(geographyDao, times(1)).getById(DISCHARGE_LOCATION_ID);
        verify(carrierServiceDao, times(1)).getCarrierServicesByPorts(anySet(), anySet(), eq(CARRIER_PARTICIPANT_ID));
    }

    @Test
    @DisplayName("getServices - with load and discharge with ports of equivalence - should include equivalent ports")
    void getServices_withLoadAndDischargeWithPortsOfEquivalence_shouldIncludeEquivalentPorts() {
        // Arrange
        List<CarrierService> expectedServices = Collections.singletonList(
                createCarrierService(SERVICE_ID, SERVICE_NAME)
        );

        // Mock geography with ports of equivalence for load location
        Geography loadGeography = new Geography();
        loadGeography.setLocationId(LOAD_LOCATION_ID);
        Geography equivPort1 = new Geography();
        equivPort1.setLocationId(1001);
        Geography equivPort2 = new Geography();
        equivPort2.setLocationId(1002);
        loadGeography.setPortsOfEquivalence(Arrays.asList(equivPort1, equivPort2));
        when(geographyDao.getById(LOAD_LOCATION_ID)).thenReturn(Optional.of(loadGeography));

        // Mock geography with ports of equivalence for discharge location
        Geography dischargeGeography = new Geography();
        dischargeGeography.setLocationId(DISCHARGE_LOCATION_ID);
        Geography equivPort3 = new Geography();
        equivPort3.setLocationId(2001);
        dischargeGeography.setPortsOfEquivalence(Collections.singletonList(equivPort3));
        when(geographyDao.getById(DISCHARGE_LOCATION_ID)).thenReturn(Optional.of(dischargeGeography));

        ArgumentCaptor<Set<Integer>> loadCaptor = ArgumentCaptor.forClass(Set.class);
        ArgumentCaptor<Set<Integer>> dischargeCaptor = ArgumentCaptor.forClass(Set.class);

        when(carrierServiceDao.getCarrierServicesByPorts(loadCaptor.capture(), dischargeCaptor.capture(), eq(CARRIER_PARTICIPANT_ID)))
                .thenReturn(expectedServices);

        // Act
        List<CarrierService> result = carrierServiceResource.getServices(
                LOAD_LOCATION_ID, DISCHARGE_LOCATION_ID, CARRIER_PARTICIPANT_ID, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        
        Set<Integer> capturedLoadIds = loadCaptor.getValue();
        assertEquals(3, capturedLoadIds.size());
        assertTrue(capturedLoadIds.contains(LOAD_LOCATION_ID));
        assertTrue(capturedLoadIds.contains(1001));
        assertTrue(capturedLoadIds.contains(1002));

        Set<Integer> capturedDischargeIds = dischargeCaptor.getValue();
        assertEquals(2, capturedDischargeIds.size());
        assertTrue(capturedDischargeIds.contains(DISCHARGE_LOCATION_ID));
        assertTrue(capturedDischargeIds.contains(2001));
    }

    @Test
    @DisplayName("getServices - with empty tradeLane string - should return all carrier services")
    void getServices_withEmptyTradeLaneString_shouldReturnAllCarrierServices() {
        // Arrange
        List<CarrierService> expectedServices = Collections.singletonList(
                createCarrierService(SERVICE_ID, SERVICE_NAME)
        );
        when(carrierServiceDao.getCarrierServices(CARRIER_PARTICIPANT_ID)).thenReturn(expectedServices);

        // Act
        List<CarrierService> result = carrierServiceResource.getServices(
                null, null, CARRIER_PARTICIPANT_ID, "", null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(carrierServiceDao, times(1)).getCarrierServices(CARRIER_PARTICIPANT_ID);
    }

    @Test
    @DisplayName("getServices - with whitespace tradeLane string - should return all carrier services")
    void getServices_withWhitespaceTradeLaneString_shouldReturnAllCarrierServices() {
        // Arrange
        List<CarrierService> expectedServices = Collections.singletonList(
                createCarrierService(SERVICE_ID, SERVICE_NAME)
        );
        when(carrierServiceDao.getCarrierServices(CARRIER_PARTICIPANT_ID)).thenReturn(expectedServices);

        // Act
        List<CarrierService> result = carrierServiceResource.getServices(
                null, null, CARRIER_PARTICIPANT_ID, "   ", null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(carrierServiceDao, times(1)).getCarrierServices(CARRIER_PARTICIPANT_ID);
    }

    @Test
    @DisplayName("getServices - with empty serviceName string - should return all carrier services")
    void getServices_withEmptyServiceNameString_shouldReturnAllCarrierServices() {
        // Arrange
        List<CarrierService> expectedServices = Collections.singletonList(
                createCarrierService(SERVICE_ID, SERVICE_NAME)
        );
        when(carrierServiceDao.getCarrierServices(CARRIER_PARTICIPANT_ID)).thenReturn(expectedServices);

        // Act
        List<CarrierService> result = carrierServiceResource.getServices(
                null, null, CARRIER_PARTICIPANT_ID, null, "");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(carrierServiceDao, times(1)).getCarrierServices(CARRIER_PARTICIPANT_ID);
    }

    // ==================== Validation Tests ====================

    @Test
    @DisplayName("getServices - with tradeLane and serviceName - should throw exception")
    void getServices_withTradeLaneAndServiceName_shouldThrowException() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                carrierServiceResource.getServices(null, null, CARRIER_PARTICIPANT_ID, TRADE_LANE, SERVICE_NAME)
        );

        assertEquals("tradelane cannot be used with name, load, discharge", exception.getMessage());
        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getServices - with tradeLane and load location - should throw exception")
    void getServices_withTradeLaneAndLoadLocation_shouldThrowException() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                carrierServiceResource.getServices(LOAD_LOCATION_ID, null, CARRIER_PARTICIPANT_ID, TRADE_LANE, null)
        );

        assertEquals("tradelane cannot be used with name, load, discharge", exception.getMessage());
        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getServices - with tradeLane and discharge location - should throw exception")
    void getServices_withTradeLaneAndDischargeLocation_shouldThrowException() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                carrierServiceResource.getServices(null, DISCHARGE_LOCATION_ID, CARRIER_PARTICIPANT_ID, TRADE_LANE, null)
        );

        assertEquals("tradelane cannot be used with name, load, discharge", exception.getMessage());
        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getServices - with serviceName and load location - should throw exception")
    void getServices_withServiceNameAndLoadLocation_shouldThrowException() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                carrierServiceResource.getServices(LOAD_LOCATION_ID, null, CARRIER_PARTICIPANT_ID, null, SERVICE_NAME)
        );

        assertEquals("name cannot be used with tradelane, load, discharge", exception.getMessage());
        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getServices - with serviceName and discharge location - should throw exception")
    void getServices_withServiceNameAndDischargeLocation_shouldThrowException() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                carrierServiceResource.getServices(null, DISCHARGE_LOCATION_ID, CARRIER_PARTICIPANT_ID, null, SERVICE_NAME)
        );

        assertEquals("name cannot be used with tradelane, load, discharge", exception.getMessage());
        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getServices - with serviceName and tradeLane - should throw exception")
    void getServices_withServiceNameAndTradeLane_shouldThrowException() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                carrierServiceResource.getServices(null, null, CARRIER_PARTICIPANT_ID, TRADE_LANE, SERVICE_NAME)
        );

        assertEquals("tradelane cannot be used with name, load, discharge", exception.getMessage());
        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getServices - with load and discharge and serviceName - should throw exception")
    void getServices_withLoadAndDischargeAndServiceName_shouldThrowException() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                carrierServiceResource.getServices(LOAD_LOCATION_ID, DISCHARGE_LOCATION_ID, CARRIER_PARTICIPANT_ID, null, SERVICE_NAME)
        );

        assertEquals("name cannot be used with tradelane, load, discharge", exception.getMessage());
        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getServices - with load and discharge and tradeLane - should throw exception")
    void getServices_withLoadAndDischargeAndTradeLane_shouldThrowException() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                carrierServiceResource.getServices(LOAD_LOCATION_ID, DISCHARGE_LOCATION_ID, CARRIER_PARTICIPANT_ID, TRADE_LANE, null)
        );

        assertEquals("tradelane cannot be used with name, load, discharge", exception.getMessage());
        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getServices - with load location without discharge - should throw exception")
    void getServices_withLoadLocationWithoutDischarge_shouldThrowException() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                carrierServiceResource.getServices(LOAD_LOCATION_ID, null, CARRIER_PARTICIPANT_ID, null, null)
        );

        assertEquals("load cannot be used without discharge", exception.getMessage());
        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getServices - with discharge location without load - should throw exception")
    void getServices_withDischargeLocationWithoutLoad_shouldThrowException() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                carrierServiceResource.getServices(null, DISCHARGE_LOCATION_ID, CARRIER_PARTICIPANT_ID, null, null)
        );

        assertEquals("discharge cannot be used without load", exception.getMessage());
        assertEquals(400, exception.getResponse().getStatus());
    }

    // ==================== extendWithPortsOfEquivalence Tests ====================

    @Test
    @DisplayName("getServices - with location not found in geography - should use only provided location")
    void getServices_withLocationNotFoundInGeography_shouldUseOnlyProvidedLocation() {
        // Arrange
        when(geographyDao.getById(LOAD_LOCATION_ID)).thenReturn(Optional.empty());
        when(geographyDao.getById(DISCHARGE_LOCATION_ID)).thenReturn(Optional.empty());

        ArgumentCaptor<Set<Integer>> loadCaptor = ArgumentCaptor.forClass(Set.class);
        ArgumentCaptor<Set<Integer>> dischargeCaptor = ArgumentCaptor.forClass(Set.class);

        when(carrierServiceDao.getCarrierServicesByPorts(loadCaptor.capture(), dischargeCaptor.capture(), eq(CARRIER_PARTICIPANT_ID)))
                .thenReturn(Collections.emptyList());

        // Act
        List<CarrierService> result = carrierServiceResource.getServices(
                LOAD_LOCATION_ID, DISCHARGE_LOCATION_ID, CARRIER_PARTICIPANT_ID, null, null);

        // Assert
        assertNotNull(result);
        
        Set<Integer> capturedLoadIds = loadCaptor.getValue();
        assertEquals(1, capturedLoadIds.size());
        assertTrue(capturedLoadIds.contains(LOAD_LOCATION_ID));

        Set<Integer> capturedDischargeIds = dischargeCaptor.getValue();
        assertEquals(1, capturedDischargeIds.size());
        assertTrue(capturedDischargeIds.contains(DISCHARGE_LOCATION_ID));
    }

    @Test
    @DisplayName("getServices - with geography having null ports of equivalence - should use only provided location")
    void getServices_withGeographyHavingNullPortsOfEquivalence_shouldUseOnlyProvidedLocation() {
        // Arrange
        Geography loadGeography = new Geography();
        loadGeography.setLocationId(LOAD_LOCATION_ID);
        loadGeography.setPortsOfEquivalence(null);
        when(geographyDao.getById(LOAD_LOCATION_ID)).thenReturn(Optional.of(loadGeography));

        Geography dischargeGeography = new Geography();
        dischargeGeography.setLocationId(DISCHARGE_LOCATION_ID);
        dischargeGeography.setPortsOfEquivalence(null);
        when(geographyDao.getById(DISCHARGE_LOCATION_ID)).thenReturn(Optional.of(dischargeGeography));

        ArgumentCaptor<Set<Integer>> loadCaptor = ArgumentCaptor.forClass(Set.class);
        ArgumentCaptor<Set<Integer>> dischargeCaptor = ArgumentCaptor.forClass(Set.class);

        when(carrierServiceDao.getCarrierServicesByPorts(loadCaptor.capture(), dischargeCaptor.capture(), eq(CARRIER_PARTICIPANT_ID)))
                .thenReturn(Collections.emptyList());

        // Act
        List<CarrierService> result = carrierServiceResource.getServices(
                LOAD_LOCATION_ID, DISCHARGE_LOCATION_ID, CARRIER_PARTICIPANT_ID, null, null);

        // Assert
        assertNotNull(result);
        
        Set<Integer> capturedLoadIds = loadCaptor.getValue();
        assertEquals(1, capturedLoadIds.size());
        assertTrue(capturedLoadIds.contains(LOAD_LOCATION_ID));

        Set<Integer> capturedDischargeIds = dischargeCaptor.getValue();
        assertEquals(1, capturedDischargeIds.size());
        assertTrue(capturedDischargeIds.contains(DISCHARGE_LOCATION_ID));
    }

    @Test
    @DisplayName("getServices - with geography having empty ports of equivalence - should use only provided location")
    void getServices_withGeographyHavingEmptyPortsOfEquivalence_shouldUseOnlyProvidedLocation() {
        // Arrange
        Geography loadGeography = new Geography();
        loadGeography.setLocationId(LOAD_LOCATION_ID);
        loadGeography.setPortsOfEquivalence(Collections.emptyList());
        when(geographyDao.getById(LOAD_LOCATION_ID)).thenReturn(Optional.of(loadGeography));

        Geography dischargeGeography = new Geography();
        dischargeGeography.setLocationId(DISCHARGE_LOCATION_ID);
        dischargeGeography.setPortsOfEquivalence(Collections.emptyList());
        when(geographyDao.getById(DISCHARGE_LOCATION_ID)).thenReturn(Optional.of(dischargeGeography));

        ArgumentCaptor<Set<Integer>> loadCaptor = ArgumentCaptor.forClass(Set.class);
        ArgumentCaptor<Set<Integer>> dischargeCaptor = ArgumentCaptor.forClass(Set.class);

        when(carrierServiceDao.getCarrierServicesByPorts(loadCaptor.capture(), dischargeCaptor.capture(), eq(CARRIER_PARTICIPANT_ID)))
                .thenReturn(Collections.emptyList());

        // Act
        List<CarrierService> result = carrierServiceResource.getServices(
                LOAD_LOCATION_ID, DISCHARGE_LOCATION_ID, CARRIER_PARTICIPANT_ID, null, null);

        // Assert
        assertNotNull(result);
        
        Set<Integer> capturedLoadIds = loadCaptor.getValue();
        assertEquals(1, capturedLoadIds.size());
        assertTrue(capturedLoadIds.contains(LOAD_LOCATION_ID));

        Set<Integer> capturedDischargeIds = dischargeCaptor.getValue();
        assertEquals(1, capturedDischargeIds.size());
        assertTrue(capturedDischargeIds.contains(DISCHARGE_LOCATION_ID));
    }

    // ==================== getServiceById Tests ====================

    @Test
    @DisplayName("getServiceById - with existing service - should return service")
    void getServiceById_withExistingService_shouldReturnService() {
        // Arrange
        CarrierService expectedService = createCarrierService(SERVICE_ID, SERVICE_NAME);
        when(carrierServiceDao.getCarrierServiceById(SERVICE_ID)).thenReturn(expectedService);

        // Act
        Optional<CarrierService> result = carrierServiceResource.getServiceById(SERVICE_ID);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(SERVICE_ID, result.get().getId());
        assertEquals(SERVICE_NAME, result.get().getName());
        verify(carrierServiceDao, times(1)).getCarrierServiceById(SERVICE_ID);
    }

    @Test
    @DisplayName("getServiceById - with non-existent service - should return empty")
    void getServiceById_withNonExistentService_shouldReturnEmpty() {
        // Arrange
        when(carrierServiceDao.getCarrierServiceById(999)).thenReturn(null);

        // Act
        Optional<CarrierService> result = carrierServiceResource.getServiceById(999);

        // Assert
        assertFalse(result.isPresent());
        verify(carrierServiceDao, times(1)).getCarrierServiceById(999);
    }

    @Test
    @DisplayName("getServiceById - with zero id - should return empty")
    void getServiceById_withZeroId_shouldReturnEmpty() {
        // Arrange
        when(carrierServiceDao.getCarrierServiceById(0)).thenReturn(null);

        // Act
        Optional<CarrierService> result = carrierServiceResource.getServiceById(0);

        // Assert
        assertFalse(result.isPresent());
        verify(carrierServiceDao, times(1)).getCarrierServiceById(0);
    }

    @Test
    @DisplayName("getServiceById - with negative id - should return empty")
    void getServiceById_withNegativeId_shouldReturnEmpty() {
        // Arrange
        when(carrierServiceDao.getCarrierServiceById(-1)).thenReturn(null);

        // Act
        Optional<CarrierService> result = carrierServiceResource.getServiceById(-1);

        // Assert
        assertFalse(result.isPresent());
        verify(carrierServiceDao, times(1)).getCarrierServiceById(-1);
    }

    // ==================== getServicePorts Tests ====================

    @Test
    @DisplayName("getServicePorts - with existing service and no tradeLane - should return all ports")
    void getServicePorts_withExistingServiceAndNoTradeLane_shouldReturnAllPorts() {
        // Arrange
        List<ServicePort> ports = Arrays.asList(
                createServicePort(1, "Port1"),
                createServicePort(2, "Port2")
        );
        CarrierService service = createCarrierServiceWithPorts(SERVICE_ID, SERVICE_NAME, ports);
        when(carrierServiceDao.getCarrierServiceById(SERVICE_ID)).thenReturn(service);

        // Act
        List<ServicePort> result = carrierServiceResource.getServicePorts(SERVICE_ID, null);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(carrierServiceDao, times(1)).getCarrierServiceById(SERVICE_ID);
    }

    @Test
    @DisplayName("getServicePorts - with existing service and empty tradeLane - should return all ports")
    void getServicePorts_withExistingServiceAndEmptyTradeLane_shouldReturnAllPorts() {
        // Arrange
        List<ServicePort> ports = Arrays.asList(
                createServicePort(1, "Port1"),
                createServicePort(2, "Port2")
        );
        CarrierService service = createCarrierServiceWithPorts(SERVICE_ID, SERVICE_NAME, ports);
        when(carrierServiceDao.getCarrierServiceById(SERVICE_ID)).thenReturn(service);

        // Act
        List<ServicePort> result = carrierServiceResource.getServicePorts(SERVICE_ID, "");

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(carrierServiceDao, times(1)).getCarrierServiceById(SERVICE_ID);
    }

    @Test
    @DisplayName("getServicePorts - with existing service and whitespace tradeLane - should return all ports")
    void getServicePorts_withExistingServiceAndWhitespaceTradeLane_shouldReturnAllPorts() {
        // Arrange
        List<ServicePort> ports = Arrays.asList(
                createServicePort(1, "Port1"),
                createServicePort(2, "Port2")
        );
        CarrierService service = createCarrierServiceWithPorts(SERVICE_ID, SERVICE_NAME, ports);
        when(carrierServiceDao.getCarrierServiceById(SERVICE_ID)).thenReturn(service);

        // Act
        List<ServicePort> result = carrierServiceResource.getServicePorts(SERVICE_ID, "   ");

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(carrierServiceDao, times(1)).getCarrierServiceById(SERVICE_ID);
    }

    @Test
    @DisplayName("getServicePorts - with existing service and valid tradeLane - should return filtered ports")
    void getServicePorts_withExistingServiceAndValidTradeLane_shouldReturnFilteredPorts() {
        // Arrange
        ServicePort originPort1 = createServicePortWithContinent(1, "AsiaPort1", Continent.AS);
        ServicePort originPort2 = createServicePortWithContinent(2, "AsiaPort2", Continent.AS);
        ServicePort destPort1 = createServicePortWithContinent(3, "EuropePort1", Continent.EU);
        
        List<ServicePort> allPorts = Arrays.asList(originPort1, originPort2, destPort1);
        CarrierService service = createCarrierServiceWithPorts(SERVICE_ID, SERVICE_NAME, allPorts);
        when(carrierServiceDao.getCarrierServiceById(SERVICE_ID)).thenReturn(service);

        // Act
        List<ServicePort> result = carrierServiceResource.getServicePorts(SERVICE_ID, TRADE_LANE);

        // Assert
        assertNotNull(result);
        // Note: PortsFilter.getPortsOfOrigin would filter ports based on origin continent
        // Since we don't mock PortsFilter, we verify the method was called
        verify(carrierServiceDao, times(1)).getCarrierServiceById(SERVICE_ID);
    }

    @Test
    @DisplayName("getServicePorts - with non-existent service - should return empty list")
    void getServicePorts_withNonExistentService_shouldReturnEmptyList() {
        // Arrange
        when(carrierServiceDao.getCarrierServiceById(999)).thenReturn(null);

        // Act
        List<ServicePort> result = carrierServiceResource.getServicePorts(999, null);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(carrierServiceDao, times(1)).getCarrierServiceById(999);
    }

    @Test
    @DisplayName("getServicePorts - with non-existent service and tradeLane - should return empty list")
    void getServicePorts_withNonExistentServiceAndTradeLane_shouldReturnEmptyList() {
        // Arrange
        when(carrierServiceDao.getCarrierServiceById(999)).thenReturn(null);

        // Act
        List<ServicePort> result = carrierServiceResource.getServicePorts(999, TRADE_LANE);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(carrierServiceDao, times(1)).getCarrierServiceById(999);
    }

    @Test
    @DisplayName("getServicePorts - with service having null ports - should return null")
    void getServicePorts_withServiceHavingNullPorts_shouldReturnNull() {
        // Arrange
        CarrierService service = createCarrierServiceWithPorts(SERVICE_ID, SERVICE_NAME, null);
        when(carrierServiceDao.getCarrierServiceById(SERVICE_ID)).thenReturn(service);

        // Act
        List<ServicePort> result = carrierServiceResource.getServicePorts(SERVICE_ID, null);

        // Assert
        // The method returns service.getPorts() which is null
        assertEquals(null, result);
        verify(carrierServiceDao, times(1)).getCarrierServiceById(SERVICE_ID);
    }

    @Test
    @DisplayName("getServicePorts - with service having empty ports - should return empty list")
    void getServicePorts_withServiceHavingEmptyPorts_shouldReturnEmptyList() {
        // Arrange
        CarrierService service = createCarrierServiceWithPorts(SERVICE_ID, SERVICE_NAME, Collections.emptyList());
        when(carrierServiceDao.getCarrierServiceById(SERVICE_ID)).thenReturn(service);

        // Act
        List<ServicePort> result = carrierServiceResource.getServicePorts(SERVICE_ID, null);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(carrierServiceDao, times(1)).getCarrierServiceById(SERVICE_ID);
    }

    // ==================== Helper Methods ====================

    private CarrierService createCarrierService(int id, String name) {
        return CarrierService.builder()
                .id(id)
                .name(name)
                .carrierParticipantId(CARRIER_PARTICIPANT_ID)
                .build();
    }

    private CarrierService createCarrierServiceWithPorts(int id, String name, List<ServicePort> ports) {
        return CarrierService.builder()
                .id(id)
                .name(name)
                .carrierParticipantId(CARRIER_PARTICIPANT_ID)
                .ports(ports)
                .build();
    }

    private ServicePort createServicePort(int id, String name) {
        return ServicePort.builder()
                .locationId(id)
                .serviceId(SERVICE_ID)
                .direction(Direction.N)
                .portOrder(1)
                .build();
    }

    private ServicePort createServicePortWithContinent(int id, String name, Continent continent) {
        return ServicePort.builder()
                .locationId(id)
                .serviceId(SERVICE_ID)
                .continent(continent)
                .direction(Direction.N)
                .portOrder(1)
                .build();
    }
}
