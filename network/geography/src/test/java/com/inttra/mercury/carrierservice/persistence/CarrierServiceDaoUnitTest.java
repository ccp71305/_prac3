package com.inttra.mercury.carrierservice.persistence;

import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.model.ServiceByPortsPredicate;
import com.inttra.mercury.geography.model.Continent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CarrierServiceDao - Unit Tests")
class CarrierServiceDaoUnitTest {

    @Mock
    private CarrierServiceMapper carrierServiceMapper;

    private CarrierServiceDao carrierServiceDao;

    private static final int CARRIER_PARTICIPANT_ID = 100;
    private static final int SERVICE_ID = 200;
    private static final String SERVICE_NAME = "TestService";
    private static final Continent FROM_CONTINENT = Continent.AS;
    private static final Continent TO_CONTINENT = Continent.EU;

    @BeforeEach
    void setUp() {
        carrierServiceDao = new CarrierServiceDao(carrierServiceMapper);
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("Constructor - with valid mapper - should initialize successfully")
    void constructor_withValidMapper_shouldInitializeSuccessfully() {
        // Act
        CarrierServiceDao dao = new CarrierServiceDao(carrierServiceMapper);

        // Assert
        assertNotNull(dao);
    }

    // ==================== getCarrierServices Tests ====================

    @Test
    @DisplayName("getCarrierServices - with valid carrier id - should return list of services")
    void getCarrierServices_withValidCarrierId_shouldReturnListOfServices() {
        // Arrange
        List<CarrierService> expectedServices = Arrays.asList(
                createCarrierService(1, "Service1"),
                createCarrierService(2, "Service2")
        );
        when(carrierServiceMapper.getCarrierServices(CARRIER_PARTICIPANT_ID)).thenReturn(expectedServices);

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServices(CARRIER_PARTICIPANT_ID);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Service1", result.get(0).getName());
        assertEquals("Service2", result.get(1).getName());
        verify(carrierServiceMapper, times(1)).getCarrierServices(CARRIER_PARTICIPANT_ID);
    }

    @Test
    @DisplayName("getCarrierServices - with no services found - should return empty list")
    void getCarrierServices_withNoServicesFound_shouldReturnEmptyList() {
        // Arrange
        when(carrierServiceMapper.getCarrierServices(CARRIER_PARTICIPANT_ID)).thenReturn(Collections.emptyList());

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServices(CARRIER_PARTICIPANT_ID);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(carrierServiceMapper, times(1)).getCarrierServices(CARRIER_PARTICIPANT_ID);
    }

    @Test
    @DisplayName("getCarrierServices - with zero carrier id - should delegate to mapper")
    void getCarrierServices_withZeroCarrierId_shouldDelegateToMapper() {
        // Arrange
        when(carrierServiceMapper.getCarrierServices(0)).thenReturn(Collections.emptyList());

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServices(0);

        // Assert
        assertNotNull(result);
        verify(carrierServiceMapper, times(1)).getCarrierServices(0);
    }

    // ==================== getCarrierServicesByName Tests ====================

    @Test
    @DisplayName("getCarrierServicesByName - with valid parameters - should return matching services")
    void getCarrierServicesByName_withValidParameters_shouldReturnMatchingServices() {
        // Arrange
        List<CarrierService> expectedServices = Collections.singletonList(
                createCarrierService(SERVICE_ID, SERVICE_NAME)
        );
        when(carrierServiceMapper.getCarrierServiceByName(CARRIER_PARTICIPANT_ID, SERVICE_NAME))
                .thenReturn(expectedServices);

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServicesByName(CARRIER_PARTICIPANT_ID, SERVICE_NAME);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(SERVICE_NAME, result.get(0).getName());
        verify(carrierServiceMapper, times(1)).getCarrierServiceByName(CARRIER_PARTICIPANT_ID, SERVICE_NAME);
    }

    @Test
    @DisplayName("getCarrierServicesByName - with null carrier id - should delegate to mapper")
    void getCarrierServicesByName_withNullCarrierId_shouldDelegateToMapper() {
        // Arrange
        when(carrierServiceMapper.getCarrierServiceByName(null, SERVICE_NAME)).thenReturn(Collections.emptyList());

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServicesByName(null, SERVICE_NAME);

        // Assert
        assertNotNull(result);
        verify(carrierServiceMapper, times(1)).getCarrierServiceByName(null, SERVICE_NAME);
    }

    @Test
    @DisplayName("getCarrierServicesByName - with null service name - should delegate to mapper")
    void getCarrierServicesByName_withNullServiceName_shouldDelegateToMapper() {
        // Arrange
        when(carrierServiceMapper.getCarrierServiceByName(CARRIER_PARTICIPANT_ID, null))
                .thenReturn(Collections.emptyList());

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServicesByName(CARRIER_PARTICIPANT_ID, null);

        // Assert
        assertNotNull(result);
        verify(carrierServiceMapper, times(1)).getCarrierServiceByName(CARRIER_PARTICIPANT_ID, null);
    }

    @Test
    @DisplayName("getCarrierServicesByName - with empty service name - should delegate to mapper")
    void getCarrierServicesByName_withEmptyServiceName_shouldDelegateToMapper() {
        // Arrange
        when(carrierServiceMapper.getCarrierServiceByName(CARRIER_PARTICIPANT_ID, ""))
                .thenReturn(Collections.emptyList());

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServicesByName(CARRIER_PARTICIPANT_ID, "");

        // Assert
        assertNotNull(result);
        verify(carrierServiceMapper, times(1)).getCarrierServiceByName(CARRIER_PARTICIPANT_ID, "");
    }

    // ==================== getCarrierServiceById Tests ====================

    @Test
    @DisplayName("getCarrierServiceById - with valid id - should return service")
    void getCarrierServiceById_withValidId_shouldReturnService() {
        // Arrange
        CarrierService expectedService = createCarrierService(SERVICE_ID, SERVICE_NAME);
        when(carrierServiceMapper.getCarrierServiceById(SERVICE_ID)).thenReturn(expectedService);

        // Act
        CarrierService result = carrierServiceDao.getCarrierServiceById(SERVICE_ID);

        // Assert
        assertNotNull(result);
        assertEquals(SERVICE_ID, result.getId());
        assertEquals(SERVICE_NAME, result.getName());
        verify(carrierServiceMapper, times(1)).getCarrierServiceById(SERVICE_ID);
    }

    @Test
    @DisplayName("getCarrierServiceById - with non-existent id - should return null")
    void getCarrierServiceById_withNonExistentId_shouldReturnNull() {
        // Arrange
        when(carrierServiceMapper.getCarrierServiceById(999)).thenReturn(null);

        // Act
        CarrierService result = carrierServiceDao.getCarrierServiceById(999);

        // Assert
        assertNull(result);
        verify(carrierServiceMapper, times(1)).getCarrierServiceById(999);
    }

    @Test
    @DisplayName("getCarrierServiceById - with zero id - should delegate to mapper")
    void getCarrierServiceById_withZeroId_shouldDelegateToMapper() {
        // Arrange
        when(carrierServiceMapper.getCarrierServiceById(0)).thenReturn(null);

        // Act
        CarrierService result = carrierServiceDao.getCarrierServiceById(0);

        // Assert
        assertNull(result);
        verify(carrierServiceMapper, times(1)).getCarrierServiceById(0);
    }

    @Test
    @DisplayName("getCarrierServiceById - with negative id - should delegate to mapper")
    void getCarrierServiceById_withNegativeId_shouldDelegateToMapper() {
        // Arrange
        when(carrierServiceMapper.getCarrierServiceById(-1)).thenReturn(null);

        // Act
        CarrierService result = carrierServiceDao.getCarrierServiceById(-1);

        // Assert
        assertNull(result);
        verify(carrierServiceMapper, times(1)).getCarrierServiceById(-1);
    }

    // ==================== getCarrierServicesByTradeLane Tests ====================

    @Test
    @DisplayName("getCarrierServicesByTradeLane - with valid parameters - should return matching services")
    void getCarrierServicesByTradeLane_withValidParameters_shouldReturnMatchingServices() {
        // Arrange
        List<CarrierService> expectedServices = Arrays.asList(
                createCarrierService(1, "Asia-Europe"),
                createCarrierService(2, "Asia-Europe Express")
        );
        when(carrierServiceMapper.getCarrierServicesByTradeLane(CARRIER_PARTICIPANT_ID, FROM_CONTINENT, TO_CONTINENT))
                .thenReturn(expectedServices);

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServicesByTradeLane(
                CARRIER_PARTICIPANT_ID, FROM_CONTINENT, TO_CONTINENT);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(carrierServiceMapper, times(1))
                .getCarrierServicesByTradeLane(CARRIER_PARTICIPANT_ID, FROM_CONTINENT, TO_CONTINENT);
    }

    @Test
    @DisplayName("getCarrierServicesByTradeLane - with no matching services - should return empty list")
    void getCarrierServicesByTradeLane_withNoMatchingServices_shouldReturnEmptyList() {
        // Arrange
        when(carrierServiceMapper.getCarrierServicesByTradeLane(CARRIER_PARTICIPANT_ID, FROM_CONTINENT, TO_CONTINENT))
                .thenReturn(Collections.emptyList());

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServicesByTradeLane(
                CARRIER_PARTICIPANT_ID, FROM_CONTINENT, TO_CONTINENT);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(carrierServiceMapper, times(1))
                .getCarrierServicesByTradeLane(CARRIER_PARTICIPANT_ID, FROM_CONTINENT, TO_CONTINENT);
    }

    @Test
    @DisplayName("getCarrierServicesByTradeLane - with null continents - should delegate to mapper")
    void getCarrierServicesByTradeLane_withNullContinents_shouldDelegateToMapper() {
        // Arrange
        when(carrierServiceMapper.getCarrierServicesByTradeLane(CARRIER_PARTICIPANT_ID, null, null))
                .thenReturn(Collections.emptyList());

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServicesByTradeLane(CARRIER_PARTICIPANT_ID, null, null);

        // Assert
        assertNotNull(result);
        verify(carrierServiceMapper, times(1)).getCarrierServicesByTradeLane(CARRIER_PARTICIPANT_ID, null, null);
    }

    @Test
    @DisplayName("getCarrierServicesByTradeLane - with same from and to continent - should delegate to mapper")
    void getCarrierServicesByTradeLane_withSameFromAndToContinent_shouldDelegateToMapper() {
        // Arrange
        when(carrierServiceMapper.getCarrierServicesByTradeLane(CARRIER_PARTICIPANT_ID, FROM_CONTINENT, FROM_CONTINENT))
                .thenReturn(Collections.emptyList());

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServicesByTradeLane(
                CARRIER_PARTICIPANT_ID, FROM_CONTINENT, FROM_CONTINENT);

        // Assert
        assertNotNull(result);
        verify(carrierServiceMapper, times(1))
                .getCarrierServicesByTradeLane(CARRIER_PARTICIPANT_ID, FROM_CONTINENT, FROM_CONTINENT);
    }

    // ==================== getCarrierServicesByPorts Tests ====================

    @Test
    @DisplayName("getCarrierServicesByPorts - with valid parameters - should return matching services")
    void getCarrierServicesByPorts_withValidParameters_shouldReturnMatchingServices() {
        // Arrange
        Set<Integer> loadLocationIds = new HashSet<>(Arrays.asList(1, 2, 3));
        Set<Integer> dischargeLocationIds = new HashSet<>(Arrays.asList(4, 5, 6));
        List<CarrierService> expectedServices = Collections.singletonList(
                createCarrierService(SERVICE_ID, SERVICE_NAME)
        );

        ArgumentCaptor<ServiceByPortsPredicate> predicateCaptor = ArgumentCaptor.forClass(ServiceByPortsPredicate.class);
        when(carrierServiceMapper.getCarrierServicesByPorts(any(ServiceByPortsPredicate.class)))
                .thenReturn(expectedServices);

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServicesByPorts(
                loadLocationIds, dischargeLocationIds, CARRIER_PARTICIPANT_ID);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(carrierServiceMapper, times(1)).getCarrierServicesByPorts(predicateCaptor.capture());

        ServiceByPortsPredicate capturedPredicate = predicateCaptor.getValue();
        assertEquals(loadLocationIds, capturedPredicate.getLoadLocationIds());
        assertEquals(dischargeLocationIds, capturedPredicate.getDischargeLocationIds());
        assertEquals(CARRIER_PARTICIPANT_ID, capturedPredicate.getCarrierParticipantId());
    }

    @Test
    @DisplayName("getCarrierServicesByPorts - with null carrier participant id - should build predicate with null")
    void getCarrierServicesByPorts_withNullCarrierParticipantId_shouldBuildPredicateWithNull() {
        // Arrange
        Set<Integer> loadLocationIds = new HashSet<>(Arrays.asList(1, 2));
        Set<Integer> dischargeLocationIds = new HashSet<>(Arrays.asList(3, 4));

        ArgumentCaptor<ServiceByPortsPredicate> predicateCaptor = ArgumentCaptor.forClass(ServiceByPortsPredicate.class);
        when(carrierServiceMapper.getCarrierServicesByPorts(any(ServiceByPortsPredicate.class)))
                .thenReturn(Collections.emptyList());

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServicesByPorts(
                loadLocationIds, dischargeLocationIds, null);

        // Assert
        assertNotNull(result);
        verify(carrierServiceMapper, times(1)).getCarrierServicesByPorts(predicateCaptor.capture());

        ServiceByPortsPredicate capturedPredicate = predicateCaptor.getValue();
        assertEquals(loadLocationIds, capturedPredicate.getLoadLocationIds());
        assertEquals(dischargeLocationIds, capturedPredicate.getDischargeLocationIds());
        assertNull(capturedPredicate.getCarrierParticipantId());
    }

    @Test
    @DisplayName("getCarrierServicesByPorts - with empty location sets - should build predicate with empty sets")
    void getCarrierServicesByPorts_withEmptyLocationSets_shouldBuildPredicateWithEmptySets() {
        // Arrange
        Set<Integer> emptySet = Collections.emptySet();

        ArgumentCaptor<ServiceByPortsPredicate> predicateCaptor = ArgumentCaptor.forClass(ServiceByPortsPredicate.class);
        when(carrierServiceMapper.getCarrierServicesByPorts(any(ServiceByPortsPredicate.class)))
                .thenReturn(Collections.emptyList());

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServicesByPorts(emptySet, emptySet, CARRIER_PARTICIPANT_ID);

        // Assert
        assertNotNull(result);
        verify(carrierServiceMapper, times(1)).getCarrierServicesByPorts(predicateCaptor.capture());

        ServiceByPortsPredicate capturedPredicate = predicateCaptor.getValue();
        assertTrue(capturedPredicate.getLoadLocationIds().isEmpty());
        assertTrue(capturedPredicate.getDischargeLocationIds().isEmpty());
    }

    @Test
    @DisplayName("getCarrierServicesByPorts - with null location sets - should build predicate with null sets")
    void getCarrierServicesByPorts_withNullLocationSets_shouldBuildPredicateWithNullSets() {
        // Arrange
        ArgumentCaptor<ServiceByPortsPredicate> predicateCaptor = ArgumentCaptor.forClass(ServiceByPortsPredicate.class);
        when(carrierServiceMapper.getCarrierServicesByPorts(any(ServiceByPortsPredicate.class)))
                .thenReturn(Collections.emptyList());

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServicesByPorts(null, null, CARRIER_PARTICIPANT_ID);

        // Assert
        assertNotNull(result);
        verify(carrierServiceMapper, times(1)).getCarrierServicesByPorts(predicateCaptor.capture());

        ServiceByPortsPredicate capturedPredicate = predicateCaptor.getValue();
        assertNull(capturedPredicate.getLoadLocationIds());
        assertNull(capturedPredicate.getDischargeLocationIds());
    }

    @Test
    @DisplayName("getCarrierServicesByPorts - with single location in each set - should return services")
    void getCarrierServicesByPorts_withSingleLocationInEachSet_shouldReturnServices() {
        // Arrange
        Set<Integer> loadLocationIds = Collections.singleton(10);
        Set<Integer> dischargeLocationIds = Collections.singleton(20);
        List<CarrierService> expectedServices = Collections.singletonList(
                createCarrierService(SERVICE_ID, SERVICE_NAME)
        );

        when(carrierServiceMapper.getCarrierServicesByPorts(any(ServiceByPortsPredicate.class)))
                .thenReturn(expectedServices);

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServicesByPorts(
                loadLocationIds, dischargeLocationIds, CARRIER_PARTICIPANT_ID);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(carrierServiceMapper, times(1)).getCarrierServicesByPorts(any(ServiceByPortsPredicate.class));
    }

    @Test
    @DisplayName("getCarrierServicesByPorts - with multiple services returned - should return all services")
    void getCarrierServicesByPorts_withMultipleServicesReturned_shouldReturnAllServices() {
        // Arrange
        Set<Integer> loadLocationIds = new HashSet<>(Arrays.asList(1, 2));
        Set<Integer> dischargeLocationIds = new HashSet<>(Arrays.asList(3, 4));
        List<CarrierService> expectedServices = Arrays.asList(
                createCarrierService(1, "Service1"),
                createCarrierService(2, "Service2"),
                createCarrierService(3, "Service3")
        );

        when(carrierServiceMapper.getCarrierServicesByPorts(any(ServiceByPortsPredicate.class)))
                .thenReturn(expectedServices);

        // Act
        List<CarrierService> result = carrierServiceDao.getCarrierServicesByPorts(
                loadLocationIds, dischargeLocationIds, CARRIER_PARTICIPANT_ID);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(carrierServiceMapper, times(1)).getCarrierServicesByPorts(any(ServiceByPortsPredicate.class));
    }

    // ==================== Helper Methods ====================

    private CarrierService createCarrierService(int id, String name) {
        return CarrierService.builder()
                .id(id)
                .name(name)
                .carrierParticipantId(CARRIER_PARTICIPANT_ID)
                .build();
    }
}
