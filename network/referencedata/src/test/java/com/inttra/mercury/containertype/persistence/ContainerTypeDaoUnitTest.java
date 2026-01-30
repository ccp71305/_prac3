package com.inttra.mercury.containertype.persistence;

import com.inttra.mercury.containertype.model.ContainerType;
import com.inttra.mercury.containertype.persistence.mapper.aurora.ContainerTypeMapper;
import com.inttra.mercury.model.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ContainerTypeDao - Unit Tests")
class ContainerTypeDaoUnitTest {

    @Mock
    private ContainerTypeMapper mapper;

    @InjectMocks
    private ContainerTypeDao dao;

    @BeforeEach
    void setUp() {
        // Any common setup can go here
    }

    @Test
    @DisplayName("getContainerTypes - with all null parameters and false displayFlag - should return list")
    void getContainerTypes_withAllNullParametersAndFalseDisplayFlag_shouldReturnList() {
        // Given
        List<ContainerType> expectedList = createTestContainerTypeList(3);
        when(mapper.selectContainerTypes(any(ContainerType.class)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = dao.getContainerTypes(null, null, null, null, false);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(mapper, times(1)).selectContainerTypes(any(ContainerType.class));
    }

    @Test
    @DisplayName("getContainerTypes - with all null parameters and true displayFlag - should return list")
    void getContainerTypes_withAllNullParametersAndTrueDisplayFlag_shouldReturnList() {
        // Given
        List<ContainerType> expectedList = createTestContainerTypeList(5);
        when(mapper.selectContainerTypes(any(ContainerType.class)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = dao.getContainerTypes(null, null, null, null, true);

        // Then
        assertNotNull(result);
        assertEquals(5, result.size());
        verify(mapper, times(1)).selectContainerTypes(any(ContainerType.class));
    }

    @Test
    @DisplayName("getContainerTypes - with valid typeCode - should return filtered list")
    void getContainerTypes_withValidTypeCode_shouldReturnFilteredList() {
        // Given
        String typeCode = "20GP";
        List<ContainerType> expectedList = createTestContainerTypeList(1);
        when(mapper.selectContainerTypes(any(ContainerType.class)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = dao.getContainerTypes(typeCode, null, null, null, false);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        
        ArgumentCaptor<ContainerType> captor = ArgumentCaptor.forClass(ContainerType.class);
        verify(mapper, times(1)).selectContainerTypes(captor.capture());
        
        ContainerType capturedCriteria = captor.getValue();
        assertEquals(typeCode, capturedCriteria.getTypeCode());
        assertEquals(Status.active, capturedCriteria.getStatusCode());
    }

    @Test
    @DisplayName("getContainerTypes - with valid groupCode - should return filtered list")
    void getContainerTypes_withValidGroupCode_shouldReturnFilteredList() {
        // Given
        String groupCode = "DRY";
        List<ContainerType> expectedList = createTestContainerTypeList(10);
        when(mapper.selectContainerTypes(any(ContainerType.class)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = dao.getContainerTypes(null, groupCode, null, null, false);

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        
        ArgumentCaptor<ContainerType> captor = ArgumentCaptor.forClass(ContainerType.class);
        verify(mapper, times(1)).selectContainerTypes(captor.capture());
        
        ContainerType capturedCriteria = captor.getValue();
        assertEquals(groupCode, capturedCriteria.getGroupCode());
    }

    @Test
    @DisplayName("getContainerTypes - with valid typeCategory - should return filtered list")
    void getContainerTypes_withValidTypeCategory_shouldReturnFilteredList() {
        // Given
        String typeCategory = "STANDARD";
        List<ContainerType> expectedList = createTestContainerTypeList(15);
        when(mapper.selectContainerTypes(any(ContainerType.class)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = dao.getContainerTypes(null, null, typeCategory, null, false);

        // Then
        assertNotNull(result);
        assertEquals(15, result.size());
        
        ArgumentCaptor<ContainerType> captor = ArgumentCaptor.forClass(ContainerType.class);
        verify(mapper, times(1)).selectContainerTypes(captor.capture());
        
        ContainerType capturedCriteria = captor.getValue();
        assertEquals(typeCategory, capturedCriteria.getTypeCategory());
    }

    @Test
    @DisplayName("getContainerTypes - with valid description - should return filtered list")
    void getContainerTypes_withValidDescription_shouldReturnFilteredList() {
        // Given
        String description = "20 foot General Purpose";
        List<ContainerType> expectedList = createTestContainerTypeList(1);
        when(mapper.selectContainerTypes(any(ContainerType.class)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = dao.getContainerTypes(null, null, null, description, false);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        
        ArgumentCaptor<ContainerType> captor = ArgumentCaptor.forClass(ContainerType.class);
        verify(mapper, times(1)).selectContainerTypes(captor.capture());
        
        ContainerType capturedCriteria = captor.getValue();
        assertEquals(description, capturedCriteria.getDescription());
    }

    @Test
    @DisplayName("getContainerTypes - with all parameters specified - should return filtered list")
    void getContainerTypes_withAllParametersSpecified_shouldReturnFilteredList() {
        // Given
        String typeCode = "20GP";
        String groupCode = "DRY";
        String typeCategory = "STANDARD";
        String description = "20 foot General Purpose";
        boolean displayFlag = true;
        
        List<ContainerType> expectedList = createTestContainerTypeList(1);
        when(mapper.selectContainerTypes(any(ContainerType.class)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = dao.getContainerTypes(typeCode, groupCode, typeCategory, description, displayFlag);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        
        ArgumentCaptor<ContainerType> captor = ArgumentCaptor.forClass(ContainerType.class);
        verify(mapper, times(1)).selectContainerTypes(captor.capture());
        
        ContainerType capturedCriteria = captor.getValue();
        assertEquals(typeCode, capturedCriteria.getTypeCode());
        assertEquals(groupCode, capturedCriteria.getGroupCode());
        assertEquals(typeCategory, capturedCriteria.getTypeCategory());
        assertEquals(description, capturedCriteria.getDescription());
        assertTrue(capturedCriteria.isDisplayFlag());
        assertEquals(Status.active, capturedCriteria.getStatusCode());
    }

    @Test
    @DisplayName("getContainerTypes - with empty result from mapper - should return empty list")
    void getContainerTypes_withEmptyResultFromMapper_shouldReturnEmptyList() {
        // Given
        when(mapper.selectContainerTypes(any(ContainerType.class)))
                .thenReturn(Collections.emptyList());

        // When
        List<ContainerType> result = dao.getContainerTypes(null, null, null, null, false);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).selectContainerTypes(any(ContainerType.class));
    }

    @Test
    @DisplayName("getContainerTypes - should always set status to active")
    void getContainerTypes_shouldAlwaysSetStatusToActive() {
        // Given
        when(mapper.selectContainerTypes(any(ContainerType.class)))
                .thenReturn(Collections.emptyList());

        // When
        dao.getContainerTypes("TEST", null, null, null, false);

        // Then
        ArgumentCaptor<ContainerType> captor = ArgumentCaptor.forClass(ContainerType.class);
        verify(mapper, times(1)).selectContainerTypes(captor.capture());
        
        ContainerType capturedCriteria = captor.getValue();
        assertEquals(Status.active, capturedCriteria.getStatusCode());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("getContainerTypes - parameterized displayFlag values - should pass correctly")
    void getContainerTypes_parameterizedDisplayFlagValues_shouldPassCorrectly(boolean displayFlag) {
        // Given
        when(mapper.selectContainerTypes(any(ContainerType.class)))
                .thenReturn(createTestContainerTypeList(2));

        // When
        List<ContainerType> result = dao.getContainerTypes(null, null, null, null, displayFlag);

        // Then
        assertNotNull(result);
        
        ArgumentCaptor<ContainerType> captor = ArgumentCaptor.forClass(ContainerType.class);
        verify(mapper, times(1)).selectContainerTypes(captor.capture());
        
        ContainerType capturedCriteria = captor.getValue();
        assertEquals(displayFlag, capturedCriteria.isDisplayFlag());
    }

    @ParameterizedTest
    @ValueSource(strings = {"20GP", "40HC", "45G1", "L9P3", ""})
    @DisplayName("getContainerTypes - parameterized typeCode values - should handle correctly")
    void getContainerTypes_parameterizedTypeCodeValues_shouldHandleCorrectly(String typeCode) {
        // Given
        when(mapper.selectContainerTypes(any(ContainerType.class)))
                .thenReturn(createTestContainerTypeList(1));

        // When
        List<ContainerType> result = dao.getContainerTypes(typeCode, null, null, null, false);

        // Then
        assertNotNull(result);
        
        ArgumentCaptor<ContainerType> captor = ArgumentCaptor.forClass(ContainerType.class);
        verify(mapper).selectContainerTypes(captor.capture());
        
        ContainerType capturedCriteria = captor.getValue();
        assertEquals(typeCode, capturedCriteria.getTypeCode());
    }

    @ParameterizedTest
    @CsvSource({
        "20GP, DRY, STANDARD, 20 foot container, true",
        "40HC, DRY, HIGH_CUBE, 40 foot high cube, false",
        "45G1, REF, REEFER, 45 foot reefer, true",
        "'', '', '', '', false"
    })
    @DisplayName("getContainerTypes - multiple parameter combinations - should handle correctly")
    void getContainerTypes_multipleParameterCombinations_shouldHandleCorrectly(
            String typeCode, String groupCode, String typeCategory, String description, boolean displayFlag) {
        // Given
        when(mapper.selectContainerTypes(any(ContainerType.class)))
                .thenReturn(createTestContainerTypeList(1));

        // When
        List<ContainerType> result = dao.getContainerTypes(typeCode, groupCode, typeCategory, description, displayFlag);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        
        ArgumentCaptor<ContainerType> captor = ArgumentCaptor.forClass(ContainerType.class);
        verify(mapper).selectContainerTypes(captor.capture());
        
        ContainerType capturedCriteria = captor.getValue();
        assertEquals(typeCode, capturedCriteria.getTypeCode());
        assertEquals(groupCode, capturedCriteria.getGroupCode());
        assertEquals(typeCategory, capturedCriteria.getTypeCategory());
        assertEquals(description, capturedCriteria.getDescription());
        assertEquals(displayFlag, capturedCriteria.isDisplayFlag());
        assertEquals(Status.active, capturedCriteria.getStatusCode());
    }

    @Test
    @DisplayName("getContainerTypes - with large result set - should handle efficiently")
    void getContainerTypes_withLargeResultSet_shouldHandleEfficiently() {
        // Given
        List<ContainerType> largeList = createTestContainerTypeList(1000);
        when(mapper.selectContainerTypes(any(ContainerType.class)))
                .thenReturn(largeList);

        // When
        List<ContainerType> result = dao.getContainerTypes(null, null, null, null, false);

        // Then
        assertNotNull(result);
        assertEquals(1000, result.size());
        verify(mapper, times(1)).selectContainerTypes(any(ContainerType.class));
    }

    @Test
    @DisplayName("getContainerTypes - should build criteria with builder pattern")
    void getContainerTypes_shouldBuildCriteriaWithBuilderPattern() {
        // Given
        String typeCode = "TEST";
        String groupCode = "GRP";
        String typeCategory = "CAT";
        String description = "Test Description";
        
        when(mapper.selectContainerTypes(any(ContainerType.class)))
                .thenReturn(Collections.emptyList());

        // When
        dao.getContainerTypes(typeCode, groupCode, typeCategory, description, true);

        // Then
        ArgumentCaptor<ContainerType> captor = ArgumentCaptor.forClass(ContainerType.class);
        verify(mapper).selectContainerTypes(captor.capture());
        
        ContainerType criteria = captor.getValue();
        assertNotNull(criteria);
        assertEquals(typeCode, criteria.getTypeCode());
        assertEquals(groupCode, criteria.getGroupCode());
        assertEquals(typeCategory, criteria.getTypeCategory());
        assertEquals(description, criteria.getDescription());
        assertTrue(criteria.isDisplayFlag());
        assertEquals(Status.active, criteria.getStatusCode());
    }

    // Helper methods
    private List<ContainerType> createTestContainerTypeList(int count) {
        List<ContainerType> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            ContainerType containerType = ContainerType.builder()
                    .typeCode("TYPE" + i)
                    .groupCode("GROUP" + i)
                    .typeCategory("CATEGORY" + i)
                    .description("Description " + i)
                    .displayFlag(i % 2 == 0)
                    .statusCode(Status.active)
                    .length(20.0)
                    .width(8.0)
                    .height(8.5)
                    .teu(1.0)
                    .build();
            list.add(containerType);
        }
        return list;
    }
}
