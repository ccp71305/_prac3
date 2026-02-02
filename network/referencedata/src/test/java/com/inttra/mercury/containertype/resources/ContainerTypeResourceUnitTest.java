package com.inttra.mercury.containertype.resources;

import com.inttra.mercury.containertype.model.ContainerType;
import com.inttra.mercury.containertype.persistence.ContainerTypeDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ContainerTypeResource - Unit Tests")
class ContainerTypeResourceUnitTest {

    @Mock
    private ContainerTypeDao containerTypeDao;

    @InjectMocks
    private ContainerTypeResource resource;

    @BeforeEach
    void setUp() {
        // Common setup can go here if needed
    }

    @Test
    @DisplayName("getContainerTypes - with all parameters null and displayFlag false - should return list from DAO")
    void getContainerTypes_withAllParametersNullAndDisplayFlagFalse_shouldReturnListFromDao() {
        // Given
        List<ContainerType> expectedList = createTestContainerTypeList(5);
        when(containerTypeDao.getContainerTypes(isNull(), isNull(), isNull(), isNull(), eq(false)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = resource.getContainerTypes(null, null, null, null, false);

        // Then
        assertNotNull(result);
        assertEquals(5, result.size());
        verify(containerTypeDao, times(1)).getContainerTypes(isNull(), isNull(), isNull(), isNull(), eq(false));
    }

    @Test
    @DisplayName("getContainerTypes - with typeCode parameter - should return filtered list from DAO")
    void getContainerTypes_withTypeCodeParameter_shouldReturnFilteredListFromDao() {
        // Given
        String typeCode = "20GP";
        List<ContainerType> expectedList = createTestContainerTypeList(1);
        when(containerTypeDao.getContainerTypes(eq(typeCode), isNull(), isNull(), isNull(), eq(false)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = resource.getContainerTypes(typeCode, null, null, null, false);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(containerTypeDao, times(1)).getContainerTypes(eq(typeCode), isNull(), isNull(), isNull(), eq(false));
    }

    @Test
    @DisplayName("getContainerTypes - with groupCode parameter - should return filtered list from DAO")
    void getContainerTypes_withGroupCodeParameter_shouldReturnFilteredListFromDao() {
        // Given
        String groupCode = "DRY";
        List<ContainerType> expectedList = createTestContainerTypeList(10);
        when(containerTypeDao.getContainerTypes(isNull(), eq(groupCode), isNull(), isNull(), eq(false)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = resource.getContainerTypes(null, groupCode, null, null, false);

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(containerTypeDao, times(1)).getContainerTypes(isNull(), eq(groupCode), isNull(), isNull(), eq(false));
    }

    @Test
    @DisplayName("getContainerTypes - with typeCategory parameter - should return filtered list from DAO")
    void getContainerTypes_withTypeCategoryParameter_shouldReturnFilteredListFromDao() {
        // Given
        String typeCategory = "STANDARD";
        List<ContainerType> expectedList = createTestContainerTypeList(15);
        when(containerTypeDao.getContainerTypes(isNull(), isNull(), eq(typeCategory), isNull(), eq(false)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = resource.getContainerTypes(null, null, typeCategory, null, false);

        // Then
        assertNotNull(result);
        assertEquals(15, result.size());
        verify(containerTypeDao, times(1)).getContainerTypes(isNull(), isNull(), eq(typeCategory), isNull(), eq(false));
    }

    @Test
    @DisplayName("getContainerTypes - with description parameter - should return filtered list from DAO")
    void getContainerTypes_withDescriptionParameter_shouldReturnFilteredListFromDao() {
        // Given
        String description = "20 foot General Purpose";
        List<ContainerType> expectedList = createTestContainerTypeList(1);
        when(containerTypeDao.getContainerTypes(isNull(), isNull(), isNull(), eq(description), eq(false)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = resource.getContainerTypes(null, null, null, description, false);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(containerTypeDao, times(1)).getContainerTypes(isNull(), isNull(), isNull(), eq(description), eq(false));
    }

    @Test
    @DisplayName("getContainerTypes - with displayFlag true - should return filtered list from DAO")
    void getContainerTypes_withDisplayFlagTrue_shouldReturnFilteredListFromDao() {
        // Given
        List<ContainerType> expectedList = createTestContainerTypeList(3);
        when(containerTypeDao.getContainerTypes(isNull(), isNull(), isNull(), isNull(), eq(true)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = resource.getContainerTypes(null, null, null, null, true);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(containerTypeDao, times(1)).getContainerTypes(isNull(), isNull(), isNull(), isNull(), eq(true));
    }

    @Test
    @DisplayName("getContainerTypes - with all parameters specified - should return filtered list from DAO")
    void getContainerTypes_withAllParametersSpecified_shouldReturnFilteredListFromDao() {
        // Given
        String typeCode = "20GP";
        String groupCode = "DRY";
        String typeCategory = "STANDARD";
        String description = "20 foot General Purpose";
        boolean displayFlag = true;
        
        List<ContainerType> expectedList = createTestContainerTypeList(1);
        when(containerTypeDao.getContainerTypes(eq(typeCode), eq(groupCode), eq(typeCategory), eq(description), eq(displayFlag)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = resource.getContainerTypes(typeCode, groupCode, typeCategory, description, displayFlag);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(containerTypeDao, times(1)).getContainerTypes(eq(typeCode), eq(groupCode), eq(typeCategory), eq(description), eq(displayFlag));
    }

    @Test
    @DisplayName("getContainerTypes - with empty result from DAO - should return empty list")
    void getContainerTypes_withEmptyResultFromDao_shouldReturnEmptyList() {
        // Given
        when(containerTypeDao.getContainerTypes(isNull(), isNull(), isNull(), isNull(), eq(false)))
                .thenReturn(Collections.emptyList());

        // When
        List<ContainerType> result = resource.getContainerTypes(null, null, null, null, false);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(containerTypeDao, times(1)).getContainerTypes(isNull(), isNull(), isNull(), isNull(), eq(false));
    }

    @Test
    @DisplayName("getContainerTypes - with empty string parameters - should pass to DAO")
    void getContainerTypes_withEmptyStringParameters_shouldPassToDao() {
        // Given
        String typeCode = "";
        String groupCode = "";
        String typeCategory = "";
        String description = "";
        
        List<ContainerType> expectedList = createTestContainerTypeList(2);
        when(containerTypeDao.getContainerTypes(eq(typeCode), eq(groupCode), eq(typeCategory), eq(description), eq(false)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = resource.getContainerTypes(typeCode, groupCode, typeCategory, description, false);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(containerTypeDao, times(1)).getContainerTypes(eq(typeCode), eq(groupCode), eq(typeCategory), eq(description), eq(false));
    }

    @Test
    @DisplayName("getContainerTypes - should delegate to DAO without modification")
    void getContainerTypes_shouldDelegateToDao() {
        // Given
        String typeCode = "TEST";
        String groupCode = "GRP";
        String typeCategory = "CAT";
        String description = "Description";
        boolean displayFlag = true;
        
        List<ContainerType> expectedList = createTestContainerTypeList(5);
        when(containerTypeDao.getContainerTypes(anyString(), anyString(), anyString(), anyString(), anyBoolean()))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = resource.getContainerTypes(typeCode, groupCode, typeCategory, description, displayFlag);

        // Then
        assertNotNull(result);
        assertEquals(expectedList, result);
        verify(containerTypeDao, times(1)).getContainerTypes(eq(typeCode), eq(groupCode), eq(typeCategory), eq(description), eq(displayFlag));
    }

    @ParameterizedTest
    @CsvSource({
        "20GP, , , , false, 1",
        ", DRY, , , false, 10",
        ", , STANDARD, , false, 15",
        ", , , Test Description, false, 5",
        ", , , , true, 3",
        "20GP, DRY, STANDARD, Test, true, 1"
    })
    @DisplayName("getContainerTypes - parameterized scenarios")
    void getContainerTypes_parameterizedScenarios(String typeCode, String groupCode, String typeCategory, 
                                                   String description, boolean displayFlag, int expectedSize) {
        // Given
        List<ContainerType> expectedList = createTestContainerTypeList(expectedSize);
        when(containerTypeDao.getContainerTypes(any(), any(), any(), any(), anyBoolean()))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = resource.getContainerTypes(typeCode, groupCode, typeCategory, description, displayFlag);

        // Then
        assertNotNull(result);
        assertEquals(expectedSize, result.size());
        verify(containerTypeDao, times(1)).getContainerTypes(any(), any(), any(), any(), anyBoolean());
    }

    @Test
    @DisplayName("getContainerTypes - with large result set - should handle efficiently")
    void getContainerTypes_withLargeResultSet_shouldHandleEfficiently() {
        // Given
        List<ContainerType> largeList = createTestContainerTypeList(1000);
        when(containerTypeDao.getContainerTypes(isNull(), isNull(), isNull(), isNull(), eq(false)))
                .thenReturn(largeList);

        // When
        List<ContainerType> result = resource.getContainerTypes(null, null, null, null, false);

        // Then
        assertNotNull(result);
        assertEquals(1000, result.size());
        verify(containerTypeDao, times(1)).getContainerTypes(isNull(), isNull(), isNull(), isNull(), eq(false));
    }

    @Test
    @DisplayName("getContainerTypes - deprecated method - should return static ALL list")
    void getContainerTypes_deprecatedMethod_shouldReturnStaticAllList() {
        // When
        List<com.inttra.mercury.containertype.ContainerType> result = resource.getContainerTypes();

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(com.inttra.mercury.containertype.ContainerType.ALL, result);
        // Note: This method doesn't call the DAO, so no verify
    }

    @Test
    @DisplayName("getContainerTypes - deprecated method - should return predefined list")
    void getContainerTypes_deprecatedMethod_shouldReturnPredefinedList() {
        // When
        List<com.inttra.mercury.containertype.ContainerType> result = resource.getContainerTypes();

        // Then
        assertNotNull(result);
        assertTrue(result.size() > 0);
        // Verify it returns the static ALL constant
        assertEquals(com.inttra.mercury.containertype.ContainerType.ALL.size(), result.size());
    }

    @Test
    @DisplayName("getContainerTypes - with specific typeCode - should only call DAO once")
    void getContainerTypes_withSpecificTypeCode_shouldOnlyCallDaoOnce() {
        // Given
        String typeCode = "40HC";
        List<ContainerType> expectedList = createTestContainerTypeList(1);
        when(containerTypeDao.getContainerTypes(eq(typeCode), isNull(), isNull(), isNull(), eq(false)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = resource.getContainerTypes(typeCode, null, null, null, false);

        // Then
        assertNotNull(result);
        verify(containerTypeDao, times(1)).getContainerTypes(eq(typeCode), isNull(), isNull(), isNull(), eq(false));
    }

    @Test
    @DisplayName("getContainerTypes - should return exact list from DAO without modification")
    void getContainerTypes_shouldReturnExactListFromDao() {
        // Given
        List<ContainerType> daoList = createTestContainerTypeList(7);
        when(containerTypeDao.getContainerTypes(isNull(), isNull(), isNull(), isNull(), eq(false)))
                .thenReturn(daoList);

        // When
        List<ContainerType> result = resource.getContainerTypes(null, null, null, null, false);

        // Then
        assertNotNull(result);
        assertEquals(daoList, result);
        assertEquals(7, result.size());
    }

    @Test
    @DisplayName("getContainerTypes - with mixed null and non-null parameters - should pass all to DAO")
    void getContainerTypes_withMixedNullAndNonNullParameters_shouldPassAllToDao() {
        // Given
        String typeCode = "20GP";
        String description = "Test";
        List<ContainerType> expectedList = createTestContainerTypeList(2);
        when(containerTypeDao.getContainerTypes(eq(typeCode), isNull(), isNull(), eq(description), eq(true)))
                .thenReturn(expectedList);

        // When
        List<ContainerType> result = resource.getContainerTypes(typeCode, null, null, description, true);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(containerTypeDao, times(1)).getContainerTypes(eq(typeCode), isNull(), isNull(), eq(description), eq(true));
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
