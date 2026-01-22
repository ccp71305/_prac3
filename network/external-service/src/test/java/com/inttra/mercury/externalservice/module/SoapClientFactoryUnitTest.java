package com.inttra.mercury.externalservice.module;

import jakarta.xml.ws.BindingProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SoapClientFactoryUnitTest {

    @Test
    void configureTimeouts_returnsOrDoesNotThrow() {
        BindingProvider mockPort = mock(BindingProvider.class);
        when(mockPort.getRequestContext()).thenReturn(new java.util.HashMap<>());
        
        assertDoesNotThrow(() -> {
            var result = SoapClientFactory.configureTimeouts(mockPort, 0, 0);
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1 })
    void configureTimeouts_intBranchConnectTimeout(int val) {
        BindingProvider mockPort = mock(BindingProvider.class);
        when(mockPort.getRequestContext()).thenReturn(new java.util.HashMap<>());
        
        assertDoesNotThrow(() -> {
            var result = SoapClientFactory.configureTimeouts(mockPort, val, 0);
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1 })
    void configureTimeouts_intBranchRequestTimeout(int val) {
        BindingProvider mockPort = mock(BindingProvider.class);
        when(mockPort.getRequestContext()).thenReturn(new java.util.HashMap<>());
        
        assertDoesNotThrow(() -> {
            var result = SoapClientFactory.configureTimeouts(mockPort, 0, val);
            assertNotNull(result);
        });
    }

    @Test
    void configureTimeouts_withNullPort_returnsNull() {
        assertDoesNotThrow(() -> {
            var result = SoapClientFactory.configureTimeouts(null, 1000, 2000);
            assertNull(result);
        });
    }

    @Test
    void configureTimeouts_withNonBindingProviderPort_returnsPort() {
        String nonBindingProvider = "testString";
        assertDoesNotThrow(() -> {
            var result = SoapClientFactory.configureTimeouts(nonBindingProvider, 1000, 2000);
            assertEquals(nonBindingProvider, result);
        });
    }

    @Test
    void configureTimeouts_withNullContext_doesNotThrow() {
        BindingProvider mockPort = mock(BindingProvider.class);
        when(mockPort.getRequestContext()).thenReturn(null);
        
        assertDoesNotThrow(() -> {
            var result = SoapClientFactory.configureTimeouts(mockPort, 1000, 2000);
            assertNotNull(result);
        });
    }
}
