package com.inttra.mercury.configurationservice.persistence.aurora;

import com.inttra.mercury.configurationservice.model.UIConfigurationEntry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class UIConfigurationDaoUnitTest {

    @Mock
    private UIConfigurationMapper mapper;

    @InjectMocks
    private UIConfigurationDao uut;

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void selectAll_returnsOrDoesNotThrow() {
        UIConfigurationEntry entry = new UIConfigurationEntry();
        entry.setName("key1");
        entry.setValue("value1");
        when(mapper.selectAll()).thenReturn(List.of(entry));
        
        assertDoesNotThrow(() -> {
            var result = uut.selectAll();
            assertNotNull(result);
        });
    }

    @Test
    void selectAll_withEmptyList_returnsEmptyList() {
        when(mapper.selectAll()).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var result = uut.selectAll();
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @Test
    void selectChatbotConfig_returnsOrDoesNotThrow() {
        UIConfigurationEntry entry = new UIConfigurationEntry();
        entry.setName("chatbotKey");
        entry.setValue("chatbotValue");
        when(mapper.selectChatbotConfig()).thenReturn(List.of(entry));
        
        assertDoesNotThrow(() -> {
            var result = uut.selectChatbotConfig();
            assertNotNull(result);
        });
    }

    @Test
    void selectChatbotConfig_withEmptyList_returnsEmptyList() {
        when(mapper.selectChatbotConfig()).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var result = uut.selectChatbotConfig();
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @Test
    void selectSingleConfigurationNamedEntry_returnsOrDoesNotThrow() {
        UIConfigurationEntry entry = new UIConfigurationEntry();
        entry.setName("testName");
        entry.setValue("testValue");
        when(mapper.selectSingleConfigurationNamedEntry(anyString())).thenReturn(entry);
        
        assertDoesNotThrow(() -> {
            var result = uut.selectSingleConfigurationNamedEntry("testName");
            assertNotNull(result);
        });
    }

    @Test
    void selectSingleConfigurationNamedEntry_withNullResult_returnsNull() {
        when(mapper.selectSingleConfigurationNamedEntry(anyString())).thenReturn(null);
        
        assertDoesNotThrow(() -> {
            var result = uut.selectSingleConfigurationNamedEntry("nonExistent");
            assertNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "configName"})
    void selectSingleConfigurationNamedEntry_stringBranch(String val) {
        UIConfigurationEntry entry = new UIConfigurationEntry();
        entry.setName(val);
        entry.setValue("value");
        when(mapper.selectSingleConfigurationNamedEntry(anyString())).thenReturn(entry);
        
        assertDoesNotThrow(() -> {
            var result = uut.selectSingleConfigurationNamedEntry(val);
        });
    }
}
