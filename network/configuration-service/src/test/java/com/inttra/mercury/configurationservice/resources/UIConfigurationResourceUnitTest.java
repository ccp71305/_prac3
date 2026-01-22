package com.inttra.mercury.configurationservice.resources;

import com.inttra.mercury.configurationservice.model.UIConfigurationEntry;
import com.inttra.mercury.configurationservice.service.ConfigurationService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.doNothing;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.when;
import static  org.mockito.Mockito.lenient;

@Slf4j
@ExtendWith(MockitoExtension.class)
@Execution(ExecutionMode.CONCURRENT)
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

    // ==================== updateConfiguration Tests ====================

    @Test
    @DisplayName("Test updateConfiguration with valid configuration entry")
    void testUpdateConfigurationSuccess() {
        UIConfigurationEntry entry = createTestEntry("chatBotEnabled", "true");
        doNothing().when(configurationService).updateConfiguration(any(UIConfigurationEntry.class));

        Response result = uut.updateConfiguration(entry);

        assertNotNull(result);
        assertEquals(Response.Status.OK.getStatusCode(), result.getStatus());
        verify(configurationService, times(1)).updateConfiguration(entry);


        Map<String, String> entity = (Map<String, String>) result.getEntity();
        assertEquals("Configuration updated successfully", entity.get("message"));
        assertEquals("chatBotEnabled", entity.get("name"));
        assertEquals("true", entity.get("value"));
        log.info("Test updateConfiguration with valid configuration entry complete");
    }

    @Test
    @DisplayName("Test updateConfiguration with special characters in value")
    void testUpdateConfigurationWithSpecialCharacters() {
        UIConfigurationEntry entry = createTestEntry("specialConfig", "value@#$%^&*()");
        doNothing().when(configurationService).updateConfiguration(any(UIConfigurationEntry.class));

        Response result = uut.updateConfiguration(entry);

        assertNotNull(result);
        assertEquals(Response.Status.OK.getStatusCode(), result.getStatus());
        log.info("Test updateConfiguration with special characters in value complete");
    }

    // ==================== Error Handling Tests ====================

    @Test
    @DisplayName("Test updateConfiguration with NotFoundException returns 404")
    void testUpdateConfigurationNotFoundException() {
        UIConfigurationEntry entry = createTestEntry("nonExistentConfig", "true");
        doThrow(new NotFoundException("Configuration with name 'nonExistentConfig' does not exist"))
                .when(configurationService).updateConfiguration(any(UIConfigurationEntry.class));

        Response result = uut.updateConfiguration(entry);

        assertNotNull(result);
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), result.getStatus());

        Map<String, String> entity = (Map<String, String>) result.getEntity();
        assertTrue(entity.containsKey("error"));
        assertEquals("Configuration with name 'nonExistentConfig' does not exist", entity.get("error"));
        log.info("Test updateConfiguration with NotFoundException returns 404 complete");
    }

    @Test
    @DisplayName("Test updateConfiguration with NullPointerException returns 500")
    void testUpdateConfigurationNullPointerException() {
        UIConfigurationEntry entry = createTestEntry("testConfig", "value");
        doThrow(new NullPointerException("Null value encountered"))
                .when(configurationService).updateConfiguration(any(UIConfigurationEntry.class));

        Response result = uut.updateConfiguration(entry);

        assertNotNull(result);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), result.getStatus());


        Map<String, String> entity = (Map<String, String>) result.getEntity();
        assertEquals("Failed to update configuration", entity.get("error"));
        log.info("Test updateConfiguration with NullPointerException returns 500 complete");
    }

    @Test
    @DisplayName("Test updateConfiguration delegates to service layer")
    void testUpdateConfigurationDelegatesToService() {
        UIConfigurationEntry entry = createTestEntry("chatBotEnabled", "true");
        doNothing().when(configurationService).updateConfiguration(any(UIConfigurationEntry.class));

        uut.updateConfiguration(entry);

        verify(configurationService, times(1)).updateConfiguration(entry);
        log.info("Test updateConfiguration delegates to service layer complete");
    }

    @Test
    @DisplayName("Test updateConfiguration with multiple updates")
    void testUpdateConfigurationMultipleUpdates() {
        UIConfigurationEntry entry1 = createTestEntry("config1", "value1");
        UIConfigurationEntry entry2 = createTestEntry("config2", "value2");
        UIConfigurationEntry entry3 = createTestEntry("config3", "value3");

        doNothing().when(configurationService).updateConfiguration(any(UIConfigurationEntry.class));

        uut.updateConfiguration(entry1);
        uut.updateConfiguration(entry2);
        uut.updateConfiguration(entry3);

        verify(configurationService, times(3)).updateConfiguration(any(UIConfigurationEntry.class));
        log.info("Test updateConfiguration with multiple updates complete");
    }

    // ==================== Helper Methods ====================

    /**
     * Creates a test UIConfigurationEntry with given name and value
     *
     * @param name configuration name
     * @param value configuration value
     * @return UIConfigurationEntry object
     */
    private UIConfigurationEntry createTestEntry(String name, String value) {
        return UIConfigurationEntry.builder()
                .name(name)
                .value(value)
                .build();
    }
}
