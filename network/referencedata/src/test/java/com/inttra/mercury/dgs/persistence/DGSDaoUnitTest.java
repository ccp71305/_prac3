package com.inttra.mercury.dgs.persistence;

import com.inttra.mercury.dgs.model.DGSDetails;
import com.inttra.mercury.dgs.persistence.mapper.aurora.DGSMapper;
import org.apache.ibatis.exceptions.TooManyResultsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("DGSDao - Unit Tests")
class DGSDaoUnitTest {

    @Mock
    private DGSMapper dgsMapper;

    @InjectMocks
    private DGSDao dgsDao;

    @BeforeEach
    void setUp() {
        // Common setup can go here if needed
    }

    @Test
    @DisplayName("searchDGS - with valid input - should return list from mapper")
    void searchDGS_withValidInput_shouldReturnListFromMapper() {
        // Given
        String input = "002";
        List<DGSDetails> expectedList = createTestDGSDetailsList(5);
        when(dgsMapper.search(eq("%002%")))
                .thenReturn(expectedList);

        // When
        List<DGSDetails> result = dgsDao.searchDGS(input);

        // Then
        assertNotNull(result);
        assertEquals(5, result.size());
        verify(dgsMapper, times(1)).search(eq("%002%"));
    }

    @Test
    @DisplayName("searchDGS - should add wildcards to search input")
    void searchDGS_shouldAddWildcardsToSearchInput() {
        // Given
        String input = "test";
        List<DGSDetails> expectedList = createTestDGSDetailsList(3);
        when(dgsMapper.search(eq("%test%")))
                .thenReturn(expectedList);

        // When
        List<DGSDetails> result = dgsDao.searchDGS(input);

        // Then
        assertNotNull(result);
        verify(dgsMapper, times(1)).search(eq("%test%"));
    }

    @Test
    @DisplayName("searchDGS - with empty string - should search with wildcards only")
    void searchDGS_withEmptyString_shouldSearchWithWildcardsOnly() {
        // Given
        String input = "";
        List<DGSDetails> expectedList = createTestDGSDetailsList(10);
        when(dgsMapper.search(eq("%%")))
                .thenReturn(expectedList);

        // When
        List<DGSDetails> result = dgsDao.searchDGS(input);

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(dgsMapper, times(1)).search(eq("%%"));
    }

    @Test
    @DisplayName("searchDGS - with no results - should return empty list")
    void searchDGS_withNoResults_shouldReturnEmptyList() {
        // Given
        String input = "NOMATCH";
        when(dgsMapper.search(eq("%NOMATCH%")))
                .thenReturn(Collections.emptyList());

        // When
        List<DGSDetails> result = dgsDao.searchDGS(input);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(dgsMapper, times(1)).search(eq("%NOMATCH%"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"002", "test", "1120", "igniters", "UNDG"})
    @DisplayName("searchDGS - parameterized inputs - should add wildcards correctly")
    void searchDGS_parameterizedInputs_shouldAddWildcardsCorrectly(String input) {
        // Given
        String expectedPattern = "%" + input + "%";
        List<DGSDetails> expectedList = createTestDGSDetailsList(2);
        when(dgsMapper.search(eq(expectedPattern)))
                .thenReturn(expectedList);

        // When
        List<DGSDetails> result = dgsDao.searchDGS(input);

        // Then
        assertNotNull(result);
        verify(dgsMapper, times(1)).search(eq(expectedPattern));
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - with null variant - should call selectByUndgNumber")
    void getDGSByUndgNumberAndVariant_withNullVariant_shouldCallSelectByUndgNumber() {
        // Given
        String undg = "1120";
        DGSDetails expectedDetails = createTestDGSDetails(undg, null);
        when(dgsMapper.selectByUndgNumber(eq(undg)))
                .thenReturn(expectedDetails);

        // When
        DGSDetails result = dgsDao.getDGSByUndgNumberAndVariant(undg, null);

        // Then
        assertNotNull(result);
        assertEquals(undg, result.getUndgNumber());
        verify(dgsMapper, times(1)).selectByUndgNumber(eq(undg));
        verify(dgsMapper, times(0)).selectByUndgNumberAndVariant(anyString(), anyString());
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - with empty variant - should call selectByUndgNumber")
    void getDGSByUndgNumberAndVariant_withEmptyVariant_shouldCallSelectByUndgNumber() {
        // Given
        String undg = "1120";
        DGSDetails expectedDetails = createTestDGSDetails(undg, null);
        when(dgsMapper.selectByUndgNumber(eq(undg)))
                .thenReturn(expectedDetails);

        // When
        DGSDetails result = dgsDao.getDGSByUndgNumberAndVariant(undg, "");

        // Then
        assertNotNull(result);
        verify(dgsMapper, times(1)).selectByUndgNumber(eq(undg));
        verify(dgsMapper, times(0)).selectByUndgNumberAndVariant(anyString(), anyString());
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - with valid variant - should call selectByUndgNumberAndVariant")
    void getDGSByUndgNumberAndVariant_withValidVariant_shouldCallSelectByUndgNumberAndVariant() {
        // Given
        String undg = "1120";
        String variant = "b";
        DGSDetails expectedDetails = createTestDGSDetails(undg, variant);
        when(dgsMapper.selectByUndgNumberAndVariant(eq(undg), eq(variant)))
                .thenReturn(expectedDetails);

        // When
        DGSDetails result = dgsDao.getDGSByUndgNumberAndVariant(undg, variant);

        // Then
        assertNotNull(result);
        assertEquals(undg, result.getUndgNumber());
        assertEquals(variant, result.getVariant());
        verify(dgsMapper, times(1)).selectByUndgNumberAndVariant(eq(undg), eq(variant));
        verify(dgsMapper, times(0)).selectByUndgNumber(anyString());
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - with whitespace variant - should call selectByUndgNumberAndVariant")
    void getDGSByUndgNumberAndVariant_withWhitespaceVariant_shouldCallSelectByUndgNumberAndVariant() {
        // Given
        String undg = "1120";
        String variant = "  ";
        DGSDetails expectedDetails = createTestDGSDetails(undg, variant);
        when(dgsMapper.selectByUndgNumberAndVariant(eq(undg), eq(variant)))
                .thenReturn(expectedDetails);

        // When
        DGSDetails result = dgsDao.getDGSByUndgNumberAndVariant(undg, variant);

        // Then
        assertNotNull(result);
        verify(dgsMapper, times(1)).selectByUndgNumberAndVariant(eq(undg), eq(variant));
        verify(dgsMapper, times(0)).selectByUndgNumber(anyString());
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - when TooManyResultsException - should throw WebApplicationException")
    void getDGSByUndgNumberAndVariant_whenTooManyResultsException_shouldThrowWebApplicationException() {
        // Given
        String undg = "1120";
        when(dgsMapper.selectByUndgNumber(eq(undg)))
                .thenThrow(new TooManyResultsException("Multiple results"));

        // When/Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
            dgsDao.getDGSByUndgNumberAndVariant(undg, null)
        );

        assertTrue(exception.getMessage().contains("Multiple rows found for UNDG Number"));
        assertTrue(exception.getMessage().contains(undg));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - with variant when TooManyResultsException - should throw WebApplicationException")
    void getDGSByUndgNumberAndVariant_withVariantWhenTooManyResultsException_shouldThrowWebApplicationException() {
        // Given
        String undg = "1120";
        String variant = "a";
        when(dgsMapper.selectByUndgNumberAndVariant(eq(undg), eq(variant)))
                .thenThrow(new TooManyResultsException("Multiple results"));

        // When/Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
            dgsDao.getDGSByUndgNumberAndVariant(undg, variant)
        );

        assertTrue(exception.getMessage().contains("Multiple rows found for UNDG Number"));
        assertTrue(exception.getMessage().contains(undg));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @ParameterizedTest
    @CsvSource({
        "1120, a",
        "0002, b",
        "0350, c",
        "2000, d"
    })
    @DisplayName("getDGSByUndgNumberAndVariant - parameterized valid inputs - should return details")
    void getDGSByUndgNumberAndVariant_parameterizedValidInputs_shouldReturnDetails(String undg, String variant) {
        // Given
        DGSDetails expectedDetails = createTestDGSDetails(undg, variant);
        when(dgsMapper.selectByUndgNumberAndVariant(eq(undg), eq(variant)))
                .thenReturn(expectedDetails);

        // When
        DGSDetails result = dgsDao.getDGSByUndgNumberAndVariant(undg, variant);

        // Then
        assertNotNull(result);
        assertEquals(undg, result.getUndgNumber());
        assertEquals(variant, result.getVariant());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("getDGSByUndgNumberAndVariant - parameterized null and empty variants - should call selectByUndgNumber")
    void getDGSByUndgNumberAndVariant_parameterizedNullAndEmptyVariants_shouldCallSelectByUndgNumber(String variant) {
        // Given
        String undg = "1120";
        DGSDetails expectedDetails = createTestDGSDetails(undg, null);
        when(dgsMapper.selectByUndgNumber(eq(undg)))
                .thenReturn(expectedDetails);

        // When
        DGSDetails result = dgsDao.getDGSByUndgNumberAndVariant(undg, variant);

        // Then
        assertNotNull(result);
        verify(dgsMapper, times(1)).selectByUndgNumber(eq(undg));
    }

    @Test
    @DisplayName("searchDGS - with special characters - should handle correctly")
    void searchDGS_withSpecialCharacters_shouldHandleCorrectly() {
        // Given
        String input = "test-123";
        String expectedPattern = "%test-123%";
        List<DGSDetails> expectedList = createTestDGSDetailsList(1);
        when(dgsMapper.search(eq(expectedPattern)))
                .thenReturn(expectedList);

        // When
        List<DGSDetails> result = dgsDao.searchDGS(input);

        // Then
        assertNotNull(result);
        verify(dgsMapper, times(1)).search(eq(expectedPattern));
    }

    @Test
    @DisplayName("searchDGS - should return exact list from mapper")
    void searchDGS_shouldReturnExactListFromMapper() {
        // Given
        String input = "test";
        List<DGSDetails> mapperList = createTestDGSDetailsList(7);
        when(dgsMapper.search(anyString()))
                .thenReturn(mapperList);

        // When
        List<DGSDetails> result = dgsDao.searchDGS(input);

        // Then
        assertNotNull(result);
        assertEquals(mapperList, result);
        assertEquals(7, result.size());
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - should return exact details from mapper")
    void getDGSByUndgNumberAndVariant_shouldReturnExactDetailsFromMapper() {
        // Given
        String undg = "1120";
        String variant = "b";
        DGSDetails mapperDetails = createTestDGSDetails(undg, variant);
        when(dgsMapper.selectByUndgNumberAndVariant(eq(undg), eq(variant)))
                .thenReturn(mapperDetails);

        // When
        DGSDetails result = dgsDao.getDGSByUndgNumberAndVariant(undg, variant);

        // Then
        assertNotNull(result);
        assertEquals(mapperDetails, result);
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - exception message should contain UNDG number")
    void getDGSByUndgNumberAndVariant_exceptionMessageShouldContainUndgNumber() {
        // Given
        String undg = "TEST123";
        when(dgsMapper.selectByUndgNumber(eq(undg)))
                .thenThrow(new TooManyResultsException());

        // When/Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
            dgsDao.getDGSByUndgNumberAndVariant(undg, null)
        );

        assertTrue(exception.getMessage().contains(undg));
    }

    @Test
    @DisplayName("searchDGS - with large result set - should handle efficiently")
    void searchDGS_withLargeResultSet_shouldHandleEfficiently() {
        // Given
        String input = "test";
        List<DGSDetails> largeList = createTestDGSDetailsList(1000);
        when(dgsMapper.search(anyString()))
                .thenReturn(largeList);

        // When
        List<DGSDetails> result = dgsDao.searchDGS(input);

        // Then
        assertNotNull(result);
        assertEquals(1000, result.size());
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - with both parameters - should only call variant method")
    void getDGSByUndgNumberAndVariant_withBothParameters_shouldOnlyCallVariantMethod() {
        // Given
        String undg = "1120";
        String variant = "b";
        DGSDetails expectedDetails = createTestDGSDetails(undg, variant);
        when(dgsMapper.selectByUndgNumberAndVariant(eq(undg), eq(variant)))
                .thenReturn(expectedDetails);

        // When
        DGSDetails result = dgsDao.getDGSByUndgNumberAndVariant(undg, variant);

        // Then
        assertNotNull(result);
        verify(dgsMapper, times(1)).selectByUndgNumberAndVariant(eq(undg), eq(variant));
        verify(dgsMapper, times(0)).selectByUndgNumber(anyString());
    }

    @Test
    @DisplayName("getDGSByUndgNumberAndVariant - with null variant - should only call undg method")
    void getDGSByUndgNumberAndVariant_withNullVariant_shouldOnlyCallUndgMethod() {
        // Given
        String undg = "1120";
        DGSDetails expectedDetails = createTestDGSDetails(undg, null);
        when(dgsMapper.selectByUndgNumber(eq(undg)))
                .thenReturn(expectedDetails);

        // When
        DGSDetails result = dgsDao.getDGSByUndgNumberAndVariant(undg, null);

        // Then
        assertNotNull(result);
        verify(dgsMapper, times(1)).selectByUndgNumber(eq(undg));
        verify(dgsMapper, times(0)).selectByUndgNumberAndVariant(anyString(), anyString());
    }

    // Helper methods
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
