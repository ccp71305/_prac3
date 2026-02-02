package com.inttra.mercury.hscode.resources;

import com.inttra.mercury.hscode.model.HSChapter;
import com.inttra.mercury.hscode.model.HSCode;
import com.inttra.mercury.hscode.model.HSSubChapter;
import com.inttra.mercury.hscode.persistence.HSCodeDao;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("HSCodeResource - Unit Tests")
class HSCodeResourceUnitTest {

    @Mock
    private HSCodeDao hsCodeDao;

    @InjectMocks
    private HSCodeResource hsCodeResource;

    // ========== getAllChapters Tests ==========

    @Test
    @DisplayName("getAllChapters - should return list from DAO")
    void getAllChapters_shouldReturnListFromDao() {
        // Given
        List<HSChapter> expectedChapters = createTestHSChapterList(5);
        when(hsCodeDao.getAllChapters()).thenReturn(expectedChapters);

        // When
        List<HSChapter> result = hsCodeResource.getAllChapters();

        // Then
        assertNotNull(result);
        assertEquals(5, result.size());
        assertEquals(expectedChapters, result);
        verify(hsCodeDao, times(1)).getAllChapters();
    }

    @Test
    @DisplayName("getAllChapters - with empty result - should return empty list")
    void getAllChapters_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(hsCodeDao.getAllChapters()).thenReturn(Collections.emptyList());

        // When
        List<HSChapter> result = hsCodeResource.getAllChapters();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(hsCodeDao, times(1)).getAllChapters();
    }

    @Test
    @DisplayName("getAllChapters - exact return - should return exact DAO result")
    void getAllChapters_exactReturn_shouldReturnExactDaoResult() {
        // Given
        List<HSChapter> daoResult = createTestHSChapterList(97);
        when(hsCodeDao.getAllChapters()).thenReturn(daoResult);

        // When
        List<HSChapter> result = hsCodeResource.getAllChapters();

        // Then
        assertEquals(daoResult, result);
        verify(hsCodeDao, times(1)).getAllChapters();
    }

    // ========== getChapterByChapterCode Tests ==========

    @Test
    @DisplayName("getChapterByChapterCode - with valid code - should return list from DAO")
    void getChapterByChapterCode_withValidCode_shouldReturnListFromDao() {
        // Given
        String chapterCode = "01";
        List<HSChapter> expectedChapters = createTestHSChapterList(1);
        when(hsCodeDao.getChapterByCode(chapterCode)).thenReturn(expectedChapters);

        // When
        List<HSChapter> result = hsCodeResource.getChapterByChapterCode(chapterCode);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(hsCodeDao, times(1)).getChapterByCode(chapterCode);
    }

    @Test
    @DisplayName("getChapterByChapterCode - with null code - should delegate to DAO")
    void getChapterByChapterCode_withNullCode_shouldDelegateToDao() {
        // Given
        String chapterCode = null;
        when(hsCodeDao.getChapterByCode(chapterCode)).thenReturn(Collections.emptyList());

        // When
        List<HSChapter> result = hsCodeResource.getChapterByChapterCode(chapterCode);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(hsCodeDao, times(1)).getChapterByCode(chapterCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"01", "02", "10", "99"})
    @DisplayName("getChapterByChapterCode - parameterized codes - should delegate to DAO")
    void getChapterByChapterCode_parameterizedCodes_shouldDelegateToDao(String chapterCode) {
        // Given
        List<HSChapter> expectedChapters = createTestHSChapterList(1);
        when(hsCodeDao.getChapterByCode(chapterCode)).thenReturn(expectedChapters);

        // When
        List<HSChapter> result = hsCodeResource.getChapterByChapterCode(chapterCode);

        // Then
        assertNotNull(result);
        verify(hsCodeDao, times(1)).getChapterByCode(chapterCode);
    }

    @Test
    @DisplayName("getChapterByChapterCode - exact return - should return exact DAO result")
    void getChapterByChapterCode_exactReturn_shouldReturnExactDaoResult() {
        // Given
        String chapterCode = "01";
        List<HSChapter> daoResult = createTestHSChapterList(1);
        when(hsCodeDao.getChapterByCode(chapterCode)).thenReturn(daoResult);

        // When
        List<HSChapter> result = hsCodeResource.getChapterByChapterCode(chapterCode);

        // Then
        assertEquals(daoResult, result);
        verify(hsCodeDao, times(1)).getChapterByCode(chapterCode);
    }

    // ========== getSubChaptersForChapter Tests ==========

    @Test
    @DisplayName("getSubChaptersForChapter - with valid chapter code - should return list from DAO")
    void getSubChaptersForChapter_withValidChapterCode_shouldReturnListFromDao() {
        // Given
        String chapterCode = "01";
        List<HSSubChapter> expectedSubChapters = createTestHSSubChapterList(6);
        when(hsCodeDao.getSubChapterByChapter(chapterCode)).thenReturn(expectedSubChapters);

        // When
        List<HSSubChapter> result = hsCodeResource.getSubChaptersForChapter(chapterCode);

        // Then
        assertNotNull(result);
        assertEquals(6, result.size());
        verify(hsCodeDao, times(1)).getSubChapterByChapter(chapterCode);
    }

    @Test
    @DisplayName("getSubChaptersForChapter - with null chapter code - should delegate to DAO")
    void getSubChaptersForChapter_withNullChapterCode_shouldDelegateToDao() {
        // Given
        String chapterCode = null;
        when(hsCodeDao.getSubChapterByChapter(chapterCode)).thenReturn(Collections.emptyList());

        // When
        List<HSSubChapter> result = hsCodeResource.getSubChaptersForChapter(chapterCode);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(hsCodeDao, times(1)).getSubChapterByChapter(chapterCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"01", "02", "15", "99"})
    @DisplayName("getSubChaptersForChapter - parameterized chapter codes - should delegate to DAO")
    void getSubChaptersForChapter_parameterizedChapterCodes_shouldDelegateToDao(String chapterCode) {
        // Given
        List<HSSubChapter> expectedSubChapters = createTestHSSubChapterList(3);
        when(hsCodeDao.getSubChapterByChapter(chapterCode)).thenReturn(expectedSubChapters);

        // When
        List<HSSubChapter> result = hsCodeResource.getSubChaptersForChapter(chapterCode);

        // Then
        assertNotNull(result);
        verify(hsCodeDao, times(1)).getSubChapterByChapter(chapterCode);
    }

    @Test
    @DisplayName("getSubChaptersForChapter - exact return - should return exact DAO result")
    void getSubChaptersForChapter_exactReturn_shouldReturnExactDaoResult() {
        // Given
        String chapterCode = "01";
        List<HSSubChapter> daoResult = createTestHSSubChapterList(6);
        when(hsCodeDao.getSubChapterByChapter(chapterCode)).thenReturn(daoResult);

        // When
        List<HSSubChapter> result = hsCodeResource.getSubChaptersForChapter(chapterCode);

        // Then
        assertEquals(daoResult, result);
        verify(hsCodeDao, times(1)).getSubChapterByChapter(chapterCode);
    }

    // ========== getSubChaptersForSubChapterCode Tests ==========

    @Test
    @DisplayName("getSubChaptersForSubChapterCode - with valid codes - should return list from DAO")
    void getSubChaptersForSubChapterCode_withValidCodes_shouldReturnListFromDao() {
        // Given
        String chapterCode = "01";
        String subChapterCode = "0101";
        List<HSSubChapter> expectedSubChapters = createTestHSSubChapterList(1);
        when(hsCodeDao.getSubChapterByCode(subChapterCode)).thenReturn(expectedSubChapters);

        // When
        List<HSSubChapter> result = hsCodeResource.getSubChaptersForSubChapterCode(chapterCode, subChapterCode);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(hsCodeDao, times(1)).getSubChapterByCode(subChapterCode);
    }

    @Test
    @DisplayName("getSubChaptersForSubChapterCode - with null subChapterCode - should delegate to DAO")
    void getSubChaptersForSubChapterCode_withNullSubChapterCode_shouldDelegateToDao() {
        // Given
        String chapterCode = "01";
        String subChapterCode = null;
        when(hsCodeDao.getSubChapterByCode(subChapterCode)).thenReturn(Collections.emptyList());

        // When
        List<HSSubChapter> result = hsCodeResource.getSubChaptersForSubChapterCode(chapterCode, subChapterCode);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(hsCodeDao, times(1)).getSubChapterByCode(subChapterCode);
    }

    @ParameterizedTest
    @CsvSource({
        "01, 0101",
        "02, 0201",
        "15, 1511",
        "99, 9999"
    })
    @DisplayName("getSubChaptersForSubChapterCode - parameterized combinations - should delegate to DAO")
    void getSubChaptersForSubChapterCode_parameterizedCombinations_shouldDelegateToDao(String chapterCode, String subChapterCode) {
        // Given
        List<HSSubChapter> expectedSubChapters = createTestHSSubChapterList(1);
        when(hsCodeDao.getSubChapterByCode(subChapterCode)).thenReturn(expectedSubChapters);

        // When
        List<HSSubChapter> result = hsCodeResource.getSubChaptersForSubChapterCode(chapterCode, subChapterCode);

        // Then
        assertNotNull(result);
        verify(hsCodeDao, times(1)).getSubChapterByCode(subChapterCode);
    }

    @Test
    @DisplayName("getSubChaptersForSubChapterCode - should only use subChapterCode parameter")
    void getSubChaptersForSubChapterCode_shouldOnlyUseSubChapterCodeParameter() {
        // Given
        String chapterCode = "01";
        String subChapterCode = "0101";
        List<HSSubChapter> expectedSubChapters = createTestHSSubChapterList(1);
        when(hsCodeDao.getSubChapterByCode(subChapterCode)).thenReturn(expectedSubChapters);

        // When
        List<HSSubChapter> result = hsCodeResource.getSubChaptersForSubChapterCode(chapterCode, subChapterCode);

        // Then
        assertNotNull(result);
        verify(hsCodeDao, times(1)).getSubChapterByCode(subChapterCode);
        // Note: chapterCode parameter is not used in the implementation
    }

    // ========== getHSCodesForSubChapter Tests ==========

    @Test
    @DisplayName("getHSCodesForSubChapter - with valid codes - should return list from DAO")
    void getHSCodesForSubChapter_withValidCodes_shouldReturnListFromDao() {
        // Given
        String chapterCode = "01";
        String subChapterCode = "0101";
        List<HSCode> expectedCodes = createTestHSCodeList(4);
        when(hsCodeDao.getHSCodeByHSSubChapterCode(chapterCode, subChapterCode)).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeResource.getHSCodesForSubChapter(chapterCode, subChapterCode);

        // Then
        assertNotNull(result);
        assertEquals(4, result.size());
        verify(hsCodeDao, times(1)).getHSCodeByHSSubChapterCode(chapterCode, subChapterCode);
    }

    @Test
    @DisplayName("getHSCodesForSubChapter - with null codes - should delegate to DAO")
    void getHSCodesForSubChapter_withNullCodes_shouldDelegateToDao() {
        // Given
        String chapterCode = null;
        String subChapterCode = null;
        when(hsCodeDao.getHSCodeByHSSubChapterCode(chapterCode, subChapterCode)).thenReturn(Collections.emptyList());

        // When
        List<HSCode> result = hsCodeResource.getHSCodesForSubChapter(chapterCode, subChapterCode);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(hsCodeDao, times(1)).getHSCodeByHSSubChapterCode(chapterCode, subChapterCode);
    }

    @ParameterizedTest
    @CsvSource({
        "01, 0101",
        "02, 0201",
        "15, 1511",
        "99, 9999"
    })
    @DisplayName("getHSCodesForSubChapter - parameterized combinations - should delegate to DAO")
    void getHSCodesForSubChapter_parameterizedCombinations_shouldDelegateToDao(String chapterCode, String subChapterCode) {
        // Given
        List<HSCode> expectedCodes = createTestHSCodeList(2);
        when(hsCodeDao.getHSCodeByHSSubChapterCode(chapterCode, subChapterCode)).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeResource.getHSCodesForSubChapter(chapterCode, subChapterCode);

        // Then
        assertNotNull(result);
        verify(hsCodeDao, times(1)).getHSCodeByHSSubChapterCode(chapterCode, subChapterCode);
    }

    @Test
    @DisplayName("getHSCodesForSubChapter - exact return - should return exact DAO result")
    void getHSCodesForSubChapter_exactReturn_shouldReturnExactDaoResult() {
        // Given
        String chapterCode = "01";
        String subChapterCode = "0101";
        List<HSCode> daoResult = createTestHSCodeList(4);
        when(hsCodeDao.getHSCodeByHSSubChapterCode(chapterCode, subChapterCode)).thenReturn(daoResult);

        // When
        List<HSCode> result = hsCodeResource.getHSCodesForSubChapter(chapterCode, subChapterCode);

        // Then
        assertEquals(daoResult, result);
        verify(hsCodeDao, times(1)).getHSCodeByHSSubChapterCode(chapterCode, subChapterCode);
    }

    // ========== getHSCode Tests ==========

    @Test
    @DisplayName("getHSCode - with valid code - should return list from DAO")
    void getHSCode_withValidCode_shouldReturnListFromDao() {
        // Given
        String chapterCode = "01";
        String subChapterCode = "0101";
        String hsCode = "010121";
        List<HSCode> expectedCodes = createTestHSCodeList(1);
        when(hsCodeDao.getHSCodeByHSCode(hsCode)).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeResource.getHSCode(chapterCode, subChapterCode, hsCode);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(hsCodeDao, times(1)).getHSCodeByHSCode(hsCode);
    }

    @Test
    @DisplayName("getHSCode - with null hsCode - should delegate to DAO")
    void getHSCode_withNullHsCode_shouldDelegateToDao() {
        // Given
        String chapterCode = "01";
        String subChapterCode = "0101";
        String hsCode = null;
        when(hsCodeDao.getHSCodeByHSCode(hsCode)).thenReturn(Collections.emptyList());

        // When
        List<HSCode> result = hsCodeResource.getHSCode(chapterCode, subChapterCode, hsCode);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(hsCodeDao, times(1)).getHSCodeByHSCode(hsCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"010121", "020130", "151190", "999999"})
    @DisplayName("getHSCode - parameterized codes - should delegate to DAO")
    void getHSCode_parameterizedCodes_shouldDelegateToDao(String hsCode) {
        // Given
        String chapterCode = "01";
        String subChapterCode = "0101";
        List<HSCode> expectedCodes = createTestHSCodeList(1);
        when(hsCodeDao.getHSCodeByHSCode(hsCode)).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeResource.getHSCode(chapterCode, subChapterCode, hsCode);

        // Then
        assertNotNull(result);
        verify(hsCodeDao, times(1)).getHSCodeByHSCode(hsCode);
    }

    @Test
    @DisplayName("getHSCode - should only use hsCode parameter")
    void getHSCode_shouldOnlyUseHsCodeParameter() {
        // Given
        String chapterCode = "01";
        String subChapterCode = "0101";
        String hsCode = "010121";
        List<HSCode> expectedCodes = createTestHSCodeList(1);
        when(hsCodeDao.getHSCodeByHSCode(hsCode)).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeResource.getHSCode(chapterCode, subChapterCode, hsCode);

        // Then
        assertNotNull(result);
        verify(hsCodeDao, times(1)).getHSCodeByHSCode(hsCode);
        // Note: chapterCode and subChapterCode parameters are not used in the implementation
    }

    @Test
    @DisplayName("getHSCode - exact return - should return exact DAO result")
    void getHSCode_exactReturn_shouldReturnExactDaoResult() {
        // Given
        String chapterCode = "01";
        String subChapterCode = "0101";
        String hsCode = "010121";
        List<HSCode> daoResult = createTestHSCodeList(1);
        when(hsCodeDao.getHSCodeByHSCode(hsCode)).thenReturn(daoResult);

        // When
        List<HSCode> result = hsCodeResource.getHSCode(chapterCode, subChapterCode, hsCode);

        // Then
        assertEquals(daoResult, result);
        verify(hsCodeDao, times(1)).getHSCodeByHSCode(hsCode);
    }

    // ========== searchHSCode Tests ==========

    @Test
    @DisplayName("searchHSCode - with valid input - should return list from DAO")
    void searchHSCode_withValidInput_shouldReturnListFromDao() {
        // Given
        String input = "01";
        List<HSCode> expectedCodes = createTestHSCodeList(756);
        when(hsCodeDao.searchHS(input)).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeResource.searchHSCode(input);

        // Then
        assertNotNull(result);
        assertEquals(756, result.size());
        verify(hsCodeDao, times(1)).searchHS(input);
    }

    @Test
    @DisplayName("searchHSCode - with text input - should return list from DAO")
    void searchHSCode_withTextInput_shouldReturnListFromDao() {
        // Given
        String input = "Mules";
        List<HSCode> expectedCodes = createTestHSCodeList(14);
        when(hsCodeDao.searchHS(input)).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeResource.searchHSCode(input);

        // Then
        assertNotNull(result);
        assertEquals(14, result.size());
        verify(hsCodeDao, times(1)).searchHS(input);
    }

    @Test
    @DisplayName("searchHSCode - with null input - should delegate to DAO")
    void searchHSCode_withNullInput_shouldDelegateToDao() {
        // Given
        String input = null;
        when(hsCodeDao.searchHS(input)).thenReturn(Collections.emptyList());

        // When
        List<HSCode> result = hsCodeResource.searchHSCode(input);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(hsCodeDao, times(1)).searchHS(input);
    }

    @Test
    @DisplayName("searchHSCode - with empty input - should delegate to DAO")
    void searchHSCode_withEmptyInput_shouldDelegateToDao() {
        // Given
        String input = "";
        when(hsCodeDao.searchHS(input)).thenReturn(Collections.emptyList());

        // When
        List<HSCode> result = hsCodeResource.searchHSCode(input);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(hsCodeDao, times(1)).searchHS(input);
    }

    @ParameterizedTest
    @ValueSource(strings = {"01", "animal", "horse", "live", "cattle"})
    @DisplayName("searchHSCode - parameterized inputs - should delegate to DAO")
    void searchHSCode_parameterizedInputs_shouldDelegateToDao(String input) {
        // Given
        List<HSCode> expectedCodes = createTestHSCodeList(5);
        when(hsCodeDao.searchHS(input)).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeResource.searchHSCode(input);

        // Then
        assertNotNull(result);
        verify(hsCodeDao, times(1)).searchHS(input);
    }

    @Test
    @DisplayName("searchHSCode - exact return - should return exact DAO result")
    void searchHSCode_exactReturn_shouldReturnExactDaoResult() {
        // Given
        String input = "test";
        List<HSCode> daoResult = createTestHSCodeList(10);
        when(hsCodeDao.searchHS(input)).thenReturn(daoResult);

        // When
        List<HSCode> result = hsCodeResource.searchHSCode(input);

        // Then
        assertEquals(daoResult, result);
        verify(hsCodeDao, times(1)).searchHS(input);
    }

    // ========== Helper Methods ==========

    private List<HSChapter> createTestHSChapterList(int count) {
        List<HSChapter> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            HSChapter chapter = HSChapter.builder()
                    .chapterCode(String.format("%02d", i + 1))
                    .description("Chapter Description " + i)
                    .build();
            list.add(chapter);
        }
        return list;
    }

    private List<HSSubChapter> createTestHSSubChapterList(int count) {
        List<HSSubChapter> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            HSSubChapter subChapter = HSSubChapter.builder()
                    .subChapterCode(String.format("%04d", 100 + i))
                    .description("SubChapter Description " + i)
                    .build();
            list.add(subChapter);
        }
        return list;
    }

    private List<HSCode> createTestHSCodeList(int count) {
        List<HSCode> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            HSCode code = HSCode.builder()
                    .chapterCode(String.format("%02d", (i % 10) + 1))
                    .chapterCodeDescription("Chapter " + i)
                    .subChapterCode(String.format("%04d", 100 + i))
                    .subChapterDescription("SubChapter " + i)
                    .hsCode(String.format("%06d", 10000 + i))
                    .description("HS Code Description " + i)
                    .build();
            list.add(code);
        }
        return list;
    }
}
