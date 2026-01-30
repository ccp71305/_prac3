package com.inttra.mercury.dgs.service;

import com.inttra.mercury.dgs.model.DGSDetails;
import com.inttra.mercury.dgs.persistence.DGSDao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("DGSService - Unit Tests")
class DGSServiceUnitTest {

    @Mock
    private DGSDao dgsDao;

    @InjectMocks
    private DGSService dgsService;

    // ========== searchDGS Tests ==========

    @Test
    @DisplayName("searchDGS - with valid input - should return list from DAO")
    void searchDGS_withValidInput_shouldReturnListFromDao() {
        // Given
        String input = "test";
        List<DGSDetails> expectedList = createTestDGSDetailsList(3);
        when(dgsDao.searchDGS(input)).thenReturn(expectedList);

        // When
        List<DGSDetails> result = dgsService.searchDGS(input);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(expectedList, result);
        verify(dgsDao, times(1)).searchDGS(input);
    }

    @Test
    @DisplayName("searchDGS - with empty string - should delegate to DAO")
    void searchDGS_withEmptyString_shouldDelegateToDao() {
        // Given
        String input = "";
        List<DGSDetails> expectedList = Collections.emptyList();
        when(dgsDao.searchDGS(input)).thenReturn(expectedList);

        // When
        List<DGSDetails> result = dgsService.searchDGS(input);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(dgsDao, times(1)).searchDGS(input);
    }

    @Test
    @DisplayName("searchDGS - with null input - should delegate to DAO")
    void searchDGS_withNullInput_shouldDelegateToDao() {
        // Given
        String input = null;
        List<DGSDetails> expectedList = Collections.emptyList();
        when(dgsDao.searchDGS(input)).thenReturn(expectedList);

        // When
        List<DGSDetails> result = dgsService.searchDGS(input);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(dgsDao, times(1)).searchDGS(input);
    }

    @Test
    @DisplayName("searchDGS - with no results - should return empty list")
    void searchDGS_withNoResults_shouldReturnEmptyList() {
        // Given
        String input = "NOMATCH";
        when(dgsDao.searchDGS(input)).thenReturn(Collections.emptyList());

        // When
        List<DGSDetails> result = dgsService.searchDGS(input);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(dgsDao, times(1)).searchDGS(input);
    }

    @Test
    @DisplayName("searchDGS - with multiple results - should return all results")
    void searchDGS_withMultipleResults_shouldReturnAllResults() {
        // Given
        String input = "explosive";
        List<DGSDetails> expectedList = createTestDGSDetailsList(10);
        when(dgsDao.searchDGS(input)).thenReturn(expectedList);

        // When
        List<DGSDetails> result = dgsService.searchDGS(input);

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(dgsDao, times(1)).searchDGS(input);
    }

    @ParameterizedTest
    @ValueSource(strings = {"UN1203", "explosive", "flammable", "corrosive", "toxic"})
    @DisplayName("searchDGS - parameterized inputs - should delegate to DAO")
    void searchDGS_parameterizedInputs_shouldDelegateToDao(String input) {
        // Given
        List<DGSDetails> expectedList = createTestDGSDetailsList(2);
        when(dgsDao.searchDGS(anyString())).thenReturn(expectedList);

        // When
        List<DGSDetails> result = dgsService.searchDGS(input);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(dgsDao, times(1)).searchDGS(input);
    }

    @Test
    @DisplayName("searchDGS - with special characters - should delegate to DAO")
    void searchDGS_withSpecialCharacters_shouldDelegateToDao() {
        // Given
        String input = "UN-1203*";
        List<DGSDetails> expectedList = createTestDGSDetailsList(1);
        when(dgsDao.searchDGS(input)).thenReturn(expectedList);

        // When
        List<DGSDetails> result = dgsService.searchDGS(input);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(dgsDao, times(1)).searchDGS(input);
    }

    @Test
    @DisplayName("searchDGS - exact return - should return exact DAO result")
    void searchDGS_exactReturn_shouldReturnExactDaoResult() {
        // Given
        String input = "test";
        List<DGSDetails> daoResult = createTestDGSDetailsList(5);
        when(dgsDao.searchDGS(input)).thenReturn(daoResult);

        // When
        List<DGSDetails> result = dgsService.searchDGS(input);

        // Then
        assertEquals(daoResult, result);
        verify(dgsDao, times(1)).searchDGS(input);
    }

    // ========== getDGSByUndgNumberAndVariant Tests ==========

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - with valid undg and variant - should return DGSDetails from DAO")
    void getDGSByUndgNumberAndVariant_withValidUndgAndVariant_shouldReturnDgsDetailsFromDao() {
        // Given
        String undg = "1203";
        String variant = "A";
        DGSDetails expectedDetails = createTestDGSDetails(undg, variant);
        when(dgsDao.getDGSByUndgNumberAndVariant(undg, variant)).thenReturn(expectedDetails);

        // When
        DGSDetails result = dgsService.getDGSByUndgNumberAndVariant(undg, variant);

        // Then
        assertNotNull(result);
        assertEquals(undg, result.getUndgNumber());
        assertEquals(variant, result.getVariant());
        verify(dgsDao, times(1)).getDGSByUndgNumberAndVariant(undg, variant);
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - with null variant - should delegate to DAO")
    void getDGSByUndgNumberAndVariant_withNullVariant_shouldDelegateToDao() {
        // Given
        String undg = "1203";
        String variant = null;
        DGSDetails expectedDetails = createTestDGSDetails(undg, variant);
        when(dgsDao.getDGSByUndgNumberAndVariant(undg, variant)).thenReturn(expectedDetails);

        // When
        DGSDetails result = dgsService.getDGSByUndgNumberAndVariant(undg, variant);

        // Then
        assertNotNull(result);
        assertEquals(undg, result.getUndgNumber());
        verify(dgsDao, times(1)).getDGSByUndgNumberAndVariant(undg, variant);
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - with empty variant - should delegate to DAO")
    void getDGSByUndgNumberAndVariant_withEmptyVariant_shouldDelegateToDao() {
        // Given
        String undg = "1203";
        String variant = "";
        DGSDetails expectedDetails = createTestDGSDetails(undg, variant);
        when(dgsDao.getDGSByUndgNumberAndVariant(undg, variant)).thenReturn(expectedDetails);

        // When
        DGSDetails result = dgsService.getDGSByUndgNumberAndVariant(undg, variant);

        // Then
        assertNotNull(result);
        assertEquals(undg, result.getUndgNumber());
        verify(dgsDao, times(1)).getDGSByUndgNumberAndVariant(undg, variant);
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - with null undg - should delegate to DAO")
    void getDGSByUndgNumberAndVariant_withNullUndg_shouldDelegateToDao() {
        // Given
        String undg = null;
        String variant = "A";
        when(dgsDao.getDGSByUndgNumberAndVariant(undg, variant)).thenReturn(null);

        // When
        DGSDetails result = dgsService.getDGSByUndgNumberAndVariant(undg, variant);

        // Then
        assertNull(result);
        verify(dgsDao, times(1)).getDGSByUndgNumberAndVariant(undg, variant);
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - not found - should return null")
    void getDGSByUndgNumberAndVariant_notFound_shouldReturnNull() {
        // Given
        String undg = "9999";
        String variant = "Z";
        when(dgsDao.getDGSByUndgNumberAndVariant(undg, variant)).thenReturn(null);

        // When
        DGSDetails result = dgsService.getDGSByUndgNumberAndVariant(undg, variant);

        // Then
        assertNull(result);
        verify(dgsDao, times(1)).getDGSByUndgNumberAndVariant(undg, variant);
    }

    @ParameterizedTest
    @CsvSource({
        "1203, A",
        "1203, B",
        "2794, C",
        "3082, D"
    })
    @DisplayName("getDGSByUndgNumberAndVariant - parameterized combinations - should delegate to DAO")
    void getDGSByUndgNumberAndVariant_parameterizedCombinations_shouldDelegateToDao(String undg, String variant) {
        // Given
        DGSDetails expectedDetails = createTestDGSDetails(undg, variant);
        when(dgsDao.getDGSByUndgNumberAndVariant(undg, variant)).thenReturn(expectedDetails);

        // When
        DGSDetails result = dgsService.getDGSByUndgNumberAndVariant(undg, variant);

        // Then
        assertNotNull(result);
        verify(dgsDao, times(1)).getDGSByUndgNumberAndVariant(undg, variant);
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - exact return - should return exact DAO result")
    void getDGSByUndgNumberAndVariant_exactReturn_shouldReturnExactDaoResult() {
        // Given
        String undg = "1203";
        String variant = "A";
        DGSDetails daoResult = createTestDGSDetails(undg, variant);
        when(dgsDao.getDGSByUndgNumberAndVariant(undg, variant)).thenReturn(daoResult);

        // When
        DGSDetails result = dgsService.getDGSByUndgNumberAndVariant(undg, variant);

        // Then
        assertEquals(daoResult, result);
        verify(dgsDao, times(1)).getDGSByUndgNumberAndVariant(undg, variant);
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - with whitespace variant - should delegate to DAO")
    void getDGSByUndgNumberAndVariant_withWhitespaceVariant_shouldDelegateToDao() {
        // Given
        String undg = "1203";
        String variant = "   ";
        DGSDetails expectedDetails = createTestDGSDetails(undg, variant);
        when(dgsDao.getDGSByUndgNumberAndVariant(undg, variant)).thenReturn(expectedDetails);

        // When
        DGSDetails result = dgsService.getDGSByUndgNumberAndVariant(undg, variant);

        // Then
        assertNotNull(result);
        verify(dgsDao, times(1)).getDGSByUndgNumberAndVariant(undg, variant);
    }

    // ========== Helper Methods ==========

    private List<DGSDetails> createTestDGSDetailsList(int count) {
        List<DGSDetails> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            DGSDetails details = DGSDetails.builder()
                    .undgNumber("UNDG" + i)
                    .variant("V" + i)
                    .properShippingName("Shipping Name " + i)
                    .technicalNameRequired(i % 2 == 0)
                    .imoClass1("Class " + i)
                    .build();
            list.add(details);
        }
        return list;
    }

    private DGSDetails createTestDGSDetails(String undg, String variant) {
        return DGSDetails.builder()
                .undgNumber(undg)
                .variant(variant)
                .properShippingName("Test Shipping Name")
                .technicalNameRequired(true)
                .imoClass1("Test Class")
                .build();
    }
}
