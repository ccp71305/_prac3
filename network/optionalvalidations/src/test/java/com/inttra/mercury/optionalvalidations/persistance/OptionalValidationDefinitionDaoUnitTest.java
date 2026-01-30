package com.inttra.mercury.optionalvalidations.persistance;

import com.inttra.mercury.optionalvalidations.model.OptionalValidationDefinition;
import com.inttra.mercury.optionalvalidations.persistance.mapper.OptionalValidationDefinitionMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("OptionalValidationDefinitionDao - Unit Tests")
class OptionalValidationDefinitionDaoUnitTest {

    @Mock
    private OptionalValidationDefinitionMapper mapper;

    private OptionalValidationDefinitionDao dao;

    @BeforeEach
    void setUp() {
        dao = new OptionalValidationDefinitionDao(mapper);
    }

    @Test
    @DisplayName("getOptionalValidationDefinitions - with definitions available - should return list")
    void getOptionalValidationDefinitions_withDefinitionsAvailable_shouldReturnList() {
        // Given
        List<OptionalValidationDefinition> expectedDefinitions = createTestDefinitions();
        when(mapper.getOptionalValidationDefinitions()).thenReturn(expectedDefinitions);

        // When
        List<OptionalValidationDefinition> result = dao.getOptionalValidationDefinitions();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Booking", result.get(0).getModule());
        assertEquals("Rates", result.get(1).getModule());
        verify(mapper, times(1)).getOptionalValidationDefinitions();
    }

    @Test
    @DisplayName("getOptionalValidationDefinitions - with empty list - should return empty list")
    void getOptionalValidationDefinitions_withEmptyList_shouldReturnEmptyList() {
        // Given
        when(mapper.getOptionalValidationDefinitions()).thenReturn(Collections.emptyList());

        // When
        List<OptionalValidationDefinition> result = dao.getOptionalValidationDefinitions();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getOptionalValidationDefinitions();
    }

    @Test
    @DisplayName("getOptionalValidationDefinitions - multiple calls - should delegate to mapper each time")
    void getOptionalValidationDefinitions_multipleCalls_shouldDelegateToMapperEachTime() {
        // Given
        List<OptionalValidationDefinition> expectedDefinitions = createTestDefinitions();
        when(mapper.getOptionalValidationDefinitions()).thenReturn(expectedDefinitions);

        // When
        List<OptionalValidationDefinition> result1 = dao.getOptionalValidationDefinitions();
        List<OptionalValidationDefinition> result2 = dao.getOptionalValidationDefinitions();

        // Then
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(2, result1.size());
        assertEquals(2, result2.size());
        verify(mapper, times(2)).getOptionalValidationDefinitions();
    }

    @Test
    @DisplayName("getOptionalValidationDefinitions - with single definition - should return single item list")
    void getOptionalValidationDefinitions_withSingleDefinition_shouldReturnSingleItemList() {
        // Given
        OptionalValidationDefinition definition = createTestDefinition(1L, "WebBL");
        when(mapper.getOptionalValidationDefinitions()).thenReturn(Collections.singletonList(definition));

        // When
        List<OptionalValidationDefinition> result = dao.getOptionalValidationDefinitions();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("WebBL", result.get(0).getModule());
        assertEquals(1L, result.get(0).getId());
        verify(mapper, times(1)).getOptionalValidationDefinitions();
    }

    @Test
    @DisplayName("getOptionalValidationDefinitions - with multiple definitions - should return all definitions")
    void getOptionalValidationDefinitions_withMultipleDefinitions_shouldReturnAllDefinitions() {
        // Given
        List<OptionalValidationDefinition> definitions = new ArrayList<>();
        definitions.add(createTestDefinition(1L, "Booking"));
        definitions.add(createTestDefinition(2L, "Rates"));
        definitions.add(createTestDefinition(3L, "ShippingInstruction"));
        definitions.add(createTestDefinition(4L, "ContainerEvent"));
        when(mapper.getOptionalValidationDefinitions()).thenReturn(definitions);

        // When
        List<OptionalValidationDefinition> result = dao.getOptionalValidationDefinitions();

        // Then
        assertNotNull(result);
        assertEquals(4, result.size());
        assertEquals("Booking", result.get(0).getModule());
        assertEquals("Rates", result.get(1).getModule());
        assertEquals("ShippingInstruction", result.get(2).getModule());
        assertEquals("ContainerEvent", result.get(3).getModule());
        verify(mapper, times(1)).getOptionalValidationDefinitions();
    }

    @Test
    @DisplayName("constructor - with valid mapper - should create instance")
    void constructor_withValidMapper_shouldCreateInstance() {
        // When
        OptionalValidationDefinitionDao newDao = new OptionalValidationDefinitionDao(mapper);

        // Then
        assertNotNull(newDao);
    }

    @Test
    @DisplayName("getOptionalValidationDefinitions - verifies mapper interaction - should call mapper once")
    void getOptionalValidationDefinitions_verifiesMapperInteraction_shouldCallMapperOnce() {
        // Given
        List<OptionalValidationDefinition> expectedDefinitions = createTestDefinitions();
        when(mapper.getOptionalValidationDefinitions()).thenReturn(expectedDefinitions);

        // When
        dao.getOptionalValidationDefinitions();

        // Then
        verify(mapper, times(1)).getOptionalValidationDefinitions();
    }

    // Helper methods
    private List<OptionalValidationDefinition> createTestDefinitions() {
        List<OptionalValidationDefinition> definitions = new ArrayList<>();
        definitions.add(createTestDefinition(1L, "Booking"));
        definitions.add(createTestDefinition(2L, "Rates"));
        return definitions;
    }

    private OptionalValidationDefinition createTestDefinition(long id, String module) {
        return OptionalValidationDefinition.builder()
                .id(id)
                .module(module)
                .value(null)
                .build();
    }
}
