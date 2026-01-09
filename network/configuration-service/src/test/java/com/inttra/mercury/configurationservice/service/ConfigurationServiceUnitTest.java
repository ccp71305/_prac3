package com.inttra.mercury.configurationservice.service;

import com.inttra.mercury.configurationservice.config.UIServiceConfig;
import com.inttra.mercury.configurationservice.model.RumConfig;
import com.inttra.mercury.configurationservice.model.UIConfigurationEntry;
import com.inttra.mercury.configurationservice.persistence.aurora.UIConfigurationDao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;


import static org.mockito.Mockito.when;
import static  org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
public class ConfigurationServiceUnitTest {

    @Mock
    private UIConfigurationDao uiConfigurationDao;

    @Mock
    private UIServiceConfig uiServiceConfig;

    @InjectMocks
    private ConfigurationService uut;

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void getNamedConfiguration_returnsOrDoesNotThrow() {
        UIConfigurationEntry entry = new UIConfigurationEntry();
        entry.setName("testName");
        entry.setValue("testValue");
        when(uiConfigurationDao.selectSingleConfigurationNamedEntry(anyString())).thenReturn(entry);
        
        assertDoesNotThrow(() -> {
            var result = uut.getNamedConfiguration("testConfig");
            assertNotNull(result);
        });
    }

    @Test
    void getNamedConfiguration_withNullName_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.getNamedConfiguration(null);
        });
    }

    @Test
    void getNamedConfiguration_withEmptyName_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.getNamedConfiguration("");
        });
    }

    @Test
    void getNamedConfiguration_withNullEntry_returnsEmptyMap() {
        when(uiConfigurationDao.selectSingleConfigurationNamedEntry(anyString())).thenReturn(null);
        
        assertDoesNotThrow(() -> {
            var result = uut.getNamedConfiguration("testConfig");
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "configName"})
    void getNamedConfiguration_stringBranch(String val) {
        if (val == null || val.isEmpty() || val.trim().isEmpty()) {
            // Skip empty/null values as they should throw exception
            return;
        }
        UIConfigurationEntry entry = new UIConfigurationEntry();
        entry.setName(val);
        entry.setValue("value");
        when(uiConfigurationDao.selectSingleConfigurationNamedEntry(anyString())).thenReturn(entry);
        
        assertDoesNotThrow(() -> {
            var result = uut.getNamedConfiguration(val);
            assertNotNull(result);
        });
    }

    @Test
    void getAllConfigurations_returnsOrDoesNotThrow() {
        UIConfigurationEntry entry = new UIConfigurationEntry();
        entry.setName("key1");
        entry.setValue("value1");
        when(uiConfigurationDao.selectAll()).thenReturn(List.of(entry));
        
        assertDoesNotThrow(() -> {
            var result = uut.getAllConfigurations();
            assertNotNull(result);
        });
    }

    @Test
    void getAllConfigurations_withEmptyList_returnsEmptyMap() {
        when(uiConfigurationDao.selectAll()).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var result = uut.getAllConfigurations();
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @Test
    void getChatbotConfig_returnsOrDoesNotThrow() {
        UIConfigurationEntry entry = new UIConfigurationEntry();
        entry.setName("chatbotKey");
        entry.setValue("chatbotValue");
        when(uiConfigurationDao.selectChatbotConfig()).thenReturn(List.of(entry));
        
        assertDoesNotThrow(() -> {
            var result = uut.getChatbotConfig();
            assertNotNull(result);
        });
    }

    @Test
    void getChatbotConfig_withEmptyList_returnsEmptyMap() {
        when(uiConfigurationDao.selectChatbotConfig()).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var result = uut.getChatbotConfig();
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @Test
    void getRumConfig_withRumEnabledTrue_returnsConfigWithSecretKey() {
        UIConfigurationEntry entry = new UIConfigurationEntry();
        entry.setName("rumEnabled");
        entry.setValue("true");
        when(uiConfigurationDao.selectSingleConfigurationNamedEntry("rumEnabled")).thenReturn(entry);
        when(uiServiceConfig.getRumSecretKey()).thenReturn("secretKey123");
        
        assertDoesNotThrow(() -> {
            RumConfig result = uut.getRumConfig();
            assertNotNull(result);
            assertTrue(result.isEnabled());
            assertEquals("secretKey123", result.getSecretKey());
        });
    }

    @Test
    void getRumConfig_withRumEnabledFalse_returnsConfigWithDisabled() {
        UIConfigurationEntry entry = new UIConfigurationEntry();
        entry.setName("rumEnabled");
        entry.setValue("false");
        when(uiConfigurationDao.selectSingleConfigurationNamedEntry("rumEnabled")).thenReturn(entry);
        
        assertDoesNotThrow(() -> {
            RumConfig result = uut.getRumConfig();
            assertNotNull(result);
            assertFalse(result.isEnabled());
        });
    }

    @Test
    void getRumConfig_withNullEntry_returnsConfigWithDisabled() {
        when(uiConfigurationDao.selectSingleConfigurationNamedEntry("rumEnabled")).thenReturn(null);
        
        assertDoesNotThrow(() -> {
            RumConfig result = uut.getRumConfig();
            assertNotNull(result);
            assertFalse(result.isEnabled());
        });
    }

    @Test
    void getRumConfig_withRumEnabledTRUE_returnsConfigWithSecretKey() {
        UIConfigurationEntry entry = new UIConfigurationEntry();
        entry.setName("rumEnabled");
        entry.setValue("TRUE");
        when(uiConfigurationDao.selectSingleConfigurationNamedEntry("rumEnabled")).thenReturn(entry);
        when(uiServiceConfig.getRumSecretKey()).thenReturn("secretKey456");
        
        assertDoesNotThrow(() -> {
            RumConfig result = uut.getRumConfig();
            assertNotNull(result);
            assertTrue(result.isEnabled());
            assertEquals("secretKey456", result.getSecretKey());
        });
    }
}
