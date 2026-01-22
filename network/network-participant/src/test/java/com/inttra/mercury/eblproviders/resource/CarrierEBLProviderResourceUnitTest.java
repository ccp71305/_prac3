package com.inttra.mercury.eblproviders.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.eblproviders.service.CarrierEBLProviderConnectionService;

/**
 * Unit tests for CarrierEBLProviderResource
 */
@ExtendWith(MockitoExtension.class)
class CarrierEBLProviderResourceUnitTest {

    @Mock
    private CarrierEBLProviderConnectionService carrierEBLProviderConnectionService;

    @InjectMocks
    private CarrierEBLProviderResource uut;

    private CarrierEblProvider testCarrierProvider;

    @BeforeEach
    void setUp() {
        testCarrierProvider = new CarrierEblProvider();
        testCarrierProvider.setCarrierScac("TEST");
        testCarrierProvider.setEblProviders(Arrays.asList("Provider1", "Provider2"));
        testCarrierProvider.setEblProviderCodes(Arrays.asList("CODE1", "CODE2"));
    }

    // ========== Tests for findAllCarrierEblProvider ==========

    @Test
    void findAllCarrierEblProvider_withProviders_returnsList() {
        // Given
        List<CarrierEblProvider> providers = Arrays.asList(testCarrierProvider);
        when(carrierEBLProviderConnectionService.getAllActiveCarrierEblProviders()).thenReturn(providers);

        // When
        List<CarrierEblProvider> result = uut.findAllCarrierEblProvider();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("TEST", result.get(0).getCarrierScac());
        verify(carrierEBLProviderConnectionService, times(1)).getAllActiveCarrierEblProviders();
    }

    @Test
    void findAllCarrierEblProvider_withNoProviders_returnsEmptyList() {
        // Given
        when(carrierEBLProviderConnectionService.getAllActiveCarrierEblProviders()).thenReturn(Collections.emptyList());

        // When
        List<CarrierEblProvider> result = uut.findAllCarrierEblProvider();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(carrierEBLProviderConnectionService, times(1)).getAllActiveCarrierEblProviders();
    }

    @Test
    void findAllCarrierEblProvider_withMultipleProviders_returnsAllProviders() {
        // Given
        CarrierEblProvider provider2 = new CarrierEblProvider();
        provider2.setCarrierScac("TEST2");
        provider2.setEblProviders(Arrays.asList("Provider3"));
        provider2.setEblProviderCodes(Arrays.asList("CODE3"));

        List<CarrierEblProvider> providers = Arrays.asList(testCarrierProvider, provider2);
        when(carrierEBLProviderConnectionService.getAllActiveCarrierEblProviders()).thenReturn(providers);

        // When
        List<CarrierEblProvider> result = uut.findAllCarrierEblProvider();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(carrierEBLProviderConnectionService, times(1)).getAllActiveCarrierEblProviders();
    }

    @Test
    void findAllCarrierEblProvider_callsServiceOnce() {
        // Given
        when(carrierEBLProviderConnectionService.getAllActiveCarrierEblProviders()).thenReturn(Collections.emptyList());

        // When
        uut.findAllCarrierEblProvider();
        uut.findAllCarrierEblProvider();

        // Then
        verify(carrierEBLProviderConnectionService, times(2)).getAllActiveCarrierEblProviders();
    }
}
