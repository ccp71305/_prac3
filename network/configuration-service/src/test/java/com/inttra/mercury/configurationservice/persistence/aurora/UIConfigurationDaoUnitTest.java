package com.inttra.mercury.configurationservice.persistence.aurora;

import com.inttra.mercury.configurationservice.model.UIConfigurationEntry;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
@Slf4j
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

    @Test
    @DisplayName("updateUIConfigurationEntry with valid configuration entry")
    void testUpdateUIConfigurationEntry() {
        UIConfigurationEntry entry = buildEntry("chatBotEnabledForUsers", "true");
        doNothing().when(mapper).updateUIConfigurationEntry(entry);

        assertDoesNotThrow(() -> uut.updateUIConfigurationEntry(entry));

        verify(mapper, times(1)).updateUIConfigurationEntry(entry);
    }

    // ========== Edge Case Tests ==========

    @Test
    @DisplayName("Edge case: Multiple sequential updates to same config")
    void testEdgeCaseMultipleSequentialUpdates() {
        doNothing().when(mapper).updateUIConfigurationEntry(any());

        UIConfigurationEntry entry = buildEntry("frequentUpdate", "value1");

        for (int i = 1; i <= 10; i++) {
            entry.setValue("value" + i);
            uut.updateUIConfigurationEntry(entry);
        }

        verify(mapper, times(10)).updateUIConfigurationEntry(any());
        log.info("Sequential updates test passed");
    }

    private UIConfigurationEntry buildEntry(String name, String value) {
        return UIConfigurationEntry.builder()
                .name(name)
                .value(value)
                .build();
    }

}