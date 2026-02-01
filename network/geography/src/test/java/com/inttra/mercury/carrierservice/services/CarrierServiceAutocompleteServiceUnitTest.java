package com.inttra.mercury.carrierservice.services;

import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.model.CarrierServiceAutocomplete;
import com.inttra.mercury.carrierservice.model.Direction;
import com.inttra.mercury.carrierservice.model.ServicePort;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceMapper;
import com.inttra.mercury.geography.model.Continent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CarrierServiceAutocompleteService - Unit Tests")
class CarrierServiceAutocompleteServiceUnitTest {

    @Mock
    private CarrierServiceMapper carrierServiceMapper;

    private CarrierServiceAutocompleteService service;

    @BeforeEach
    void setUp() {
        service = new CarrierServiceAutocompleteService(carrierServiceMapper);
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("Constructor - with valid mapper - should initialize successfully")
    void constructor_withValidMapper_shouldInitializeSuccessfully() {
        CarrierServiceAutocompleteService newService = new CarrierServiceAutocompleteService(carrierServiceMapper);
        
        assertNotNull(newService);
    }

    // ==================== getCarrierServiceAutocompletes Tests ====================

    @Test
    @DisplayName("getCarrierServiceAutocompletes - with empty list - should return empty list")
    void getCarrierServiceAutocompletes_withEmptyList_shouldReturnEmptyList() {
        when(carrierServiceMapper.getAllCarrierServices()).thenReturn(Collections.emptyList());

        List<CarrierServiceAutocomplete> result = service.getCarrierServiceAutocompletes();

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(carrierServiceMapper, times(1)).getAllCarrierServices();
    }

    @Test
    @DisplayName("getCarrierServiceAutocompletes - with single service - should return single autocomplete")
    void getCarrierServiceAutocompletes_withSingleService_shouldReturnSingleAutocomplete() {
        CarrierService carrierService = createCarrierService(1, 100, "Service1",
                createServicePort(1, 1, Direction.N, Continent.NA, 0),
                createServicePort(1, 2, Direction.S, Continent.EU, 1));
        when(carrierServiceMapper.getAllCarrierServices()).thenReturn(Collections.singletonList(carrierService));

        List<CarrierServiceAutocomplete> result = service.getCarrierServiceAutocompletes();

        assertNotNull(result);
        assertEquals(1, result.size());
        
        CarrierServiceAutocomplete autocomplete = result.get(0);
        assertEquals(1, autocomplete.getServiceId());
        assertEquals(100, autocomplete.getCarrierId());
        assertEquals("Service1", autocomplete.getServiceName());
        assertNotNull(autocomplete.getSquashedTradeLane());
        assertEquals(2, autocomplete.getSquashedTradeLane().size());
        
        verify(carrierServiceMapper, times(1)).getAllCarrierServices();
    }

    @Test
    @DisplayName("getCarrierServiceAutocompletes - with multiple services - should return multiple autocompletes")
    void getCarrierServiceAutocompletes_withMultipleServices_shouldReturnMultipleAutocompletes() {
        CarrierService service1 = createCarrierService(1, 100, "Service1",
                createServicePort(1, 1, Direction.N, Continent.NA, 0));
        CarrierService service2 = createCarrierService(2, 200, "Service2",
                createServicePort(2, 2, Direction.S, Continent.EU, 0));
        CarrierService service3 = createCarrierService(3, 300, "Service3",
                createServicePort(3, 3, Direction.E, Continent.AS, 0));
        
        when(carrierServiceMapper.getAllCarrierServices()).thenReturn(Arrays.asList(service1, service2, service3));

        List<CarrierServiceAutocomplete> result = service.getCarrierServiceAutocompletes();

        assertNotNull(result);
        assertEquals(3, result.size());
        
        assertEquals(1, result.get(0).getServiceId());
        assertEquals(2, result.get(1).getServiceId());
        assertEquals(3, result.get(2).getServiceId());
        
        verify(carrierServiceMapper, times(1)).getAllCarrierServices();
    }

    @Test
    @DisplayName("getCarrierServiceAutocompletes - with service with no ports - should return autocomplete with empty trade lane")
    void getCarrierServiceAutocompletes_withServiceWithNoPorts_shouldReturnAutocompleteWithEmptyTradeLane() {
        CarrierService carrierService = CarrierService.builder()
                .id(1)
                .carrierParticipantId(100)
                .name("Service1")
                .ports(Collections.emptyList())
                .build();
        when(carrierServiceMapper.getAllCarrierServices()).thenReturn(Collections.singletonList(carrierService));

        List<CarrierServiceAutocomplete> result = service.getCarrierServiceAutocompletes();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(0, result.get(0).getSquashedTradeLane().size());
        
        verify(carrierServiceMapper, times(1)).getAllCarrierServices();
    }

    @Test
    @DisplayName("getCarrierServiceAutocompletes - with consecutive duplicate continents - should squash trade lane")
    void getCarrierServiceAutocompletes_withConsecutiveDuplicateContinents_shouldSquashTradeLane() {
        // Three consecutive NA continents should be squashed to two
        CarrierService carrierService = createCarrierService(1, 100, "Service1",
                createServicePort(1, 1, Direction.N, Continent.NA, 0),
                createServicePort(1, 2, Direction.N, Continent.NA, 1),
                createServicePort(1, 3, Direction.N, Continent.NA, 2));
        when(carrierServiceMapper.getAllCarrierServices()).thenReturn(Collections.singletonList(carrierService));

        List<CarrierServiceAutocomplete> result = service.getCarrierServiceAutocompletes();

        assertNotNull(result);
        assertEquals(1, result.size());
        // TradeLaneSquasher should squash three consecutive NA to two NA
        assertEquals(2, result.get(0).getSquashedTradeLane().size());
        assertEquals(Continent.NA, result.get(0).getSquashedTradeLane().get(0));
        assertEquals(Continent.NA, result.get(0).getSquashedTradeLane().get(1));
        
        verify(carrierServiceMapper, times(1)).getAllCarrierServices();
    }

    @Test
    @DisplayName("getCarrierServiceAutocompletes - with mixed continents - should preserve non-consecutive duplicates")
    void getCarrierServiceAutocompletes_withMixedContinents_shouldPreserveNonConsecutiveDuplicates() {
        // Pattern: NA, EU, NA should remain as is (no squashing)
        CarrierService carrierService = createCarrierService(1, 100, "Service1",
                createServicePort(1, 1, Direction.N, Continent.NA, 0),
                createServicePort(1, 2, Direction.S, Continent.EU, 1),
                createServicePort(1, 3, Direction.N, Continent.NA, 2));
        when(carrierServiceMapper.getAllCarrierServices()).thenReturn(Collections.singletonList(carrierService));

        List<CarrierServiceAutocomplete> result = service.getCarrierServiceAutocompletes();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(3, result.get(0).getSquashedTradeLane().size());
        assertEquals(Continent.NA, result.get(0).getSquashedTradeLane().get(0));
        assertEquals(Continent.EU, result.get(0).getSquashedTradeLane().get(1));
        assertEquals(Continent.NA, result.get(0).getSquashedTradeLane().get(2));
        
        verify(carrierServiceMapper, times(1)).getAllCarrierServices();
    }

    @Test
    @DisplayName("getCarrierServiceAutocompletes - with all different continents - should not squash")
    void getCarrierServiceAutocompletes_withAllDifferentContinents_shouldNotSquash() {
        CarrierService carrierService = createCarrierService(1, 100, "Service1",
                createServicePort(1, 1, Direction.N, Continent.NA, 0),
                createServicePort(1, 2, Direction.S, Continent.EU, 1),
                createServicePort(1, 3, Direction.E, Continent.AS, 2),
                createServicePort(1, 4, Direction.W, Continent.AF, 3));
        when(carrierServiceMapper.getAllCarrierServices()).thenReturn(Collections.singletonList(carrierService));

        List<CarrierServiceAutocomplete> result = service.getCarrierServiceAutocompletes();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(4, result.get(0).getSquashedTradeLane().size());
        
        verify(carrierServiceMapper, times(1)).getAllCarrierServices();
    }

    @Test
    @DisplayName("getCarrierServiceAutocompletes - with complex squashing pattern - should handle correctly")
    void getCarrierServiceAutocompletes_withComplexSquashingPattern_shouldHandleCorrectly() {
        // Pattern: AS, AS, AS, EU, AS, NA, NA
        // Expected: AS, AS, EU, AS, NA, NA (first three AS squashed to two)
        CarrierService carrierService = createCarrierService(1, 100, "Service1",
                createServicePort(1, 1, Direction.N, Continent.AS, 0),
                createServicePort(1, 2, Direction.N, Continent.AS, 1),
                createServicePort(1, 3, Direction.N, Continent.AS, 2),
                createServicePort(1, 4, Direction.S, Continent.EU, 3),
                createServicePort(1, 5, Direction.E, Continent.AS, 4),
                createServicePort(1, 6, Direction.W, Continent.NA, 5),
                createServicePort(1, 7, Direction.W, Continent.NA, 6));
        when(carrierServiceMapper.getAllCarrierServices()).thenReturn(Collections.singletonList(carrierService));

        List<CarrierServiceAutocomplete> result = service.getCarrierServiceAutocompletes();

        assertNotNull(result);
        assertEquals(1, result.size());
        List<Continent> tradeLane = result.get(0).getSquashedTradeLane();
        assertEquals(6, tradeLane.size());
        assertEquals(Continent.AS, tradeLane.get(0));
        assertEquals(Continent.AS, tradeLane.get(1));
        assertEquals(Continent.EU, tradeLane.get(2));
        assertEquals(Continent.AS, tradeLane.get(3));
        assertEquals(Continent.NA, tradeLane.get(4));
        assertEquals(Continent.NA, tradeLane.get(5));
        
        verify(carrierServiceMapper, times(1)).getAllCarrierServices();
    }

    @Test
    @DisplayName("getCarrierServiceAutocompletes - should not throw with valid data")
    void getCarrierServiceAutocompletes_shouldNotThrowWithValidData() {
        CarrierService carrierService = createCarrierService(1, 100, "Service1",
                createServicePort(1, 1, Direction.N, Continent.NA, 0));
        when(carrierServiceMapper.getAllCarrierServices()).thenReturn(Collections.singletonList(carrierService));

        assertDoesNotThrow(() -> service.getCarrierServiceAutocompletes());
    }

    @Test
    @DisplayName("getCarrierServiceAutocompletes - with null continent - should handle gracefully")
    void getCarrierServiceAutocompletes_withNullContinent_shouldHandleGracefully() {
        ServicePort port = ServicePort.builder()
                .serviceId(1)
                .locationId(1)
                .direction(Direction.N)
                .portOrder(0)
                .continent(null)
                .build();
        CarrierService carrierService = CarrierService.builder()
                .id(1)
                .carrierParticipantId(100)
                .name("Service1")
                .ports(Collections.singletonList(port))
                .build();
        when(carrierServiceMapper.getAllCarrierServices()).thenReturn(Collections.singletonList(carrierService));

        assertDoesNotThrow(() -> {
            List<CarrierServiceAutocomplete> result = service.getCarrierServiceAutocompletes();
            assertNotNull(result);
            assertEquals(1, result.size());
        });
    }

    @Test
    @DisplayName("getCarrierServiceAutocompletes - with multiple ports same continent - should handle correctly")
    void getCarrierServiceAutocompletes_withMultiplePortsSameContinent_shouldHandleCorrectly() {
        CarrierService carrierService = createCarrierService(1, 100, "Service1",
                createServicePort(1, 1, Direction.N, Continent.EU, 0),
                createServicePort(1, 2, Direction.S, Continent.EU, 1));
        when(carrierServiceMapper.getAllCarrierServices()).thenReturn(Collections.singletonList(carrierService));

        List<CarrierServiceAutocomplete> result = service.getCarrierServiceAutocompletes();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(2, result.get(0).getSquashedTradeLane().size());
        assertEquals(Continent.EU, result.get(0).getSquashedTradeLane().get(0));
        assertEquals(Continent.EU, result.get(0).getSquashedTradeLane().get(1));
        
        verify(carrierServiceMapper, times(1)).getAllCarrierServices();
    }

    // ==================== Private Method Coverage (via public methods) ====================

    @Test
    @DisplayName("createCarrierServiceAutocomplete - via public method - should map all fields correctly")
    void createCarrierServiceAutocomplete_viaPublicMethod_shouldMapAllFieldsCorrectly() {
        int expectedServiceId = 12345;
        int expectedCarrierId = 67890;
        String expectedServiceName = "TestService";
        
        CarrierService carrierService = createCarrierService(
                expectedServiceId, 
                expectedCarrierId, 
                expectedServiceName,
                createServicePort(expectedServiceId, 1, Direction.N, Continent.OC, 0));
        when(carrierServiceMapper.getAllCarrierServices()).thenReturn(Collections.singletonList(carrierService));

        List<CarrierServiceAutocomplete> result = service.getCarrierServiceAutocompletes();

        assertEquals(1, result.size());
        CarrierServiceAutocomplete autocomplete = result.get(0);
        assertEquals(expectedServiceId, autocomplete.getServiceId());
        assertEquals(expectedCarrierId, autocomplete.getCarrierId());
        assertEquals(expectedServiceName, autocomplete.getServiceName());
        assertNotNull(autocomplete.getSquashedTradeLane());
    }

    @Test
    @DisplayName("createCarrierServiceAutocomplete - via public method - with all continents - should test all continent types")
    void createCarrierServiceAutocomplete_viaPublicMethod_withAllContinents_shouldTestAllContinentTypes() {
        CarrierService carrierService = createCarrierService(1, 100, "Service1",
                createServicePort(1, 1, Direction.N, Continent.AF, 0),
                createServicePort(1, 2, Direction.E, Continent.AS, 1),
                createServicePort(1, 3, Direction.W, Continent.EU, 2),
                createServicePort(1, 4, Direction.N, Continent.NA, 3),
                createServicePort(1, 5, Direction.S, Continent.OC, 4),
                createServicePort(1, 6, Direction.E, Continent.SA, 5));
        when(carrierServiceMapper.getAllCarrierServices()).thenReturn(Collections.singletonList(carrierService));

        List<CarrierServiceAutocomplete> result = service.getCarrierServiceAutocompletes();

        assertNotNull(result);
        assertEquals(1, result.size());
        List<Continent> tradeLane = result.get(0).getSquashedTradeLane();
        assertEquals(6, tradeLane.size());
        assertEquals(Continent.AF, tradeLane.get(0));
        assertEquals(Continent.AS, tradeLane.get(1));
        assertEquals(Continent.EU, tradeLane.get(2));
        assertEquals(Continent.NA, tradeLane.get(3));
        assertEquals(Continent.OC, tradeLane.get(4));
        assertEquals(Continent.SA, tradeLane.get(5));
    }

    // ==================== Helper Methods ====================

    private CarrierService createCarrierService(int serviceId, int carrierId, String serviceName, ServicePort... ports) {
        return CarrierService.builder()
                .id(serviceId)
                .carrierParticipantId(carrierId)
                .name(serviceName)
                .ports(new ArrayList<>(Arrays.asList(ports)))
                .build();
    }

    private ServicePort createServicePort(int serviceId, int locationId, Direction direction, Continent continent, int portOrder) {
        return ServicePort.builder()
                .serviceId(serviceId)
                .locationId(locationId)
                .direction(direction)
                .continent(continent)
                .portOrder(portOrder)
                .build();
    }
}
