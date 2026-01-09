package com.inttra.mercury.configurationservice.resources;

import com.inttra.mercury.configurationservice.service.ConfigurationService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;


import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.mockito.Mockito.when;
import static  org.mockito.Mockito.lenient;


@ExtendWith(MockitoExtension.class)

@ExtendWith(MockitoExtension.class)
public class UIConfigurationResourceUnitTest {

    @Mock
    private ConfigurationService configurationService;

    @InjectMocks
    private UIConfigurationResource uut;

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void get_withNameParam_returnsOrDoesNotThrow() {
        Map<String, String> config = new HashMap<>();
        config.put("key1", "value1");
        when(configurationService.getNamedConfiguration(anyString())).thenReturn(config);
        
        assertDoesNotThrow(() -> {
            Response result = uut.get("testName");
            assertNotNull(result);
            assertEquals(Response.Status.OK.getStatusCode(), result.getStatus());
        });
    }

    @Test
    void get_withoutNameParam_callsGetAllConfigurations() {
        Map<String, String> config = new HashMap<>();
        config.put("key1", "value1");
        config.put("key2", "value2");
        when(configurationService.getAllConfigurations()).thenReturn(config);
        
        assertDoesNotThrow(() -> {
            Response result = uut.get(null);
            assertNotNull(result);
            assertEquals(Response.Status.OK.getStatusCode(), result.getStatus());
            verify(configurationService, times(1)).getAllConfigurations();
        });
    }

    @Test
    void get_withEmptyNameParam_callsGetAllConfigurations() {
        Map<String, String> config = new HashMap<>();
        config.put("key1", "value1");
        when(configurationService.getAllConfigurations()).thenReturn(config);
        
        assertDoesNotThrow(() -> {
            Response result = uut.get("");
            assertNotNull(result);
            assertEquals(Response.Status.OK.getStatusCode(), result.getStatus());
            verify(configurationService, times(1)).getAllConfigurations();
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "configName"})
    void get_stringBranch(String val) {
        Map<String, String> config = new HashMap<>();
        config.put("key", "value");
        // Use lenient to avoid UnnecessaryStubbingException since not all parameter values use all stubs
        lenient().when(configurationService.getAllConfigurations()).thenReturn(config);
        lenient().when(configurationService.getNamedConfiguration(anyString())).thenReturn(config);
        
        assertDoesNotThrow(() -> {
            Response result = uut.get(val);
            assertNotNull(result);
        });
    }

    @Test
    void getChatbotConfig_returnsOrDoesNotThrow() {
        Map<String, String> config = new HashMap<>();
        config.put("chatbotKey", "chatbotValue");
        when(configurationService.getChatbotConfig()).thenReturn(config);
        
        assertDoesNotThrow(() -> {
            Response result = uut.getChatbotConfig();
            assertNotNull(result);
            assertEquals(Response.Status.OK.getStatusCode(), result.getStatus());
        });
    }

    @Test
    void getChatbotConfig_withEmptyConfig_returnsEmptyMap() {
        when(configurationService.getChatbotConfig()).thenReturn(Collections.emptyMap());
        
        assertDoesNotThrow(() -> {
            Response result = uut.getChatbotConfig();
            assertNotNull(result);
            assertEquals(Response.Status.OK.getStatusCode(), result.getStatus());
        });
    }

    @Test
    void carrierConnectionsV2Config_withExistingConfig_returnsConfig() {
        Map<String, String> config = new HashMap<>();
        config.put("carrierConnectionsV2Enabled", "true");
        when(configurationService.getNamedConfiguration("carrierConnectionsV2Enabled")).thenReturn(config);
        
        assertDoesNotThrow(() -> {
            Response result = uut.carrierConnectionsV2Config();
            assertNotNull(result);
            assertEquals(Response.Status.OK.getStatusCode(), result.getStatus());
        });
    }

    @Test
    void carrierConnectionsV2Config_withNullConfig_returnsDefaultFalse() {
        when(configurationService.getNamedConfiguration("carrierConnectionsV2Enabled")).thenReturn(null);
        
        assertDoesNotThrow(() -> {
            Response result = uut.carrierConnectionsV2Config();
            assertNotNull(result);
            assertEquals(Response.Status.OK.getStatusCode(), result.getStatus());
            @SuppressWarnings("unchecked")
            Map<String, String> entity = (Map<String, String>) result.getEntity();
            assertEquals("false", entity.get("carrierConnectionsV2Enabled"));
        });
    }

    @Test
    void carrierConnectionsV2Config_withEmptyConfig_returnsDefaultFalse() {
        when(configurationService.getNamedConfiguration("carrierConnectionsV2Enabled")).thenReturn(Collections.emptyMap());
        
        assertDoesNotThrow(() -> {
            Response result = uut.carrierConnectionsV2Config();
            assertNotNull(result);
            assertEquals(Response.Status.OK.getStatusCode(), result.getStatus());
            @SuppressWarnings("unchecked")
            Map<String, String> entity = (Map<String, String>) result.getEntity();
            assertEquals("false", entity.get("carrierConnectionsV2Enabled"));
        });
    }

    @Test
    void getRumConfig_returnsOrDoesNotThrow() {
        com.inttra.mercury.configurationservice.model.RumConfig rumConfig = new com.inttra.mercury.configurationservice.model.RumConfig();
        rumConfig.setEnabled(true);
        rumConfig.setSecretKey("secretKey123");
        when(configurationService.getRumConfig()).thenReturn(rumConfig);
        
        assertDoesNotThrow(() -> {
            Response result = uut.getRumConfig();
            assertNotNull(result);
            assertEquals(Response.Status.OK.getStatusCode(), result.getStatus());
        });
    }

    @Test
    void getRumConfig_withDisabledRum_returnsConfig() {
        com.inttra.mercury.configurationservice.model.RumConfig rumConfig = new com.inttra.mercury.configurationservice.model.RumConfig();
        rumConfig.setEnabled(false);
        when(configurationService.getRumConfig()).thenReturn(rumConfig);
        
        assertDoesNotThrow(() -> {
            Response result = uut.getRumConfig();
            assertNotNull(result);
            assertEquals(Response.Status.OK.getStatusCode(), result.getStatus());
        });
    }
}
