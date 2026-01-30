package com.inttra.mercury.hscode.persistence;

import com.inttra.mercury.hscode.model.HSChapter;
import com.inttra.mercury.hscode.model.HSCode;
import com.inttra.mercury.hscode.model.HSSubChapter;
import com.inttra.mercury.hscode.persistence.mapper.aurora.HSCodeMapper;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("HSCodeDao - Unit Tests")
class HSCodeDaoUnitTest {

    @Mock
    private HSCodeMapper mapper;

    @InjectMocks
    private HSCodeDao hsCodeDao;

    // ========== getAllChapters Tests ==========

    @Test
    @DisplayName("getAllChapters - should return list from mapper")
    void getAllChapters_shouldReturnListFromMapper() {
        // Given
        List<HSChapter> expectedChapters = createTestHSChapterList(5);
        when(mapper.selectAllHSChapter()).thenReturn(expectedChapters);

        // When
        List<HSChapter> result = hsCodeDao.getAllChapters();

        // Then
        assertNotNull(result);
        assertEquals(5, result.size());
        assertEquals(expectedChapters, result);
        verify(mapper, times(1)).selectAllHSChapter();
    }

    @Test
    @DisplayName("getAllChapters - with empty result - should return empty list")
    void getAllChapters_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(mapper.selectAllHSChapter()).thenReturn(Collections.emptyList());

        // When
        List<HSChapter> result = hsCodeDao.getAllChapters();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).selectAllHSChapter();
    }

    @Test
    @DisplayName("getAllChapters - exact return - should return exact mapper result")
    void getAllChapters_exactReturn_shouldReturnExactMapperResult() {
        // Given
        List<HSChapter> mapperResult = createTestHSChapterList(3);
        when(mapper.selectAllHSChapter()).thenReturn(mapperResult);

        // When
        List<HSChapter> result = hsCodeDao.getAllChapters();

        // Then
        assertEquals(mapperResult, result);
        verify(mapper, times(1)).selectAllHSChapter();
    }

    // ========== getChapterByCode Tests ==========

    @Test
    @DisplayName("getChapterByCode - with valid code - should return list from mapper")
    void getChapterByCode_withValidCode_shouldReturnListFromMapper() {
        // Given
        String chapterCode = "01";
        List<HSChapter> expectedChapters = createTestHSChapterList(1);
        when(mapper.selectHSChapterByChapterCode(chapterCode)).thenReturn(expectedChapters);

        // When
        List<HSChapter> result = hsCodeDao.getChapterByCode(chapterCode);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).selectHSChapterByChapterCode(chapterCode);
    }

    @Test
    @DisplayName("getChapterByCode - with null code - should delegate to mapper")
    void getChapterByCode_withNullCode_shouldDelegateToMapper() {
        // Given
        String chapterCode = null;
        when(mapper.selectHSChapterByChapterCode(chapterCode)).thenReturn(Collections.emptyList());

        // When
        List<HSChapter> result = hsCodeDao.getChapterByCode(chapterCode);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).selectHSChapterByChapterCode(chapterCode);
    }

    @Test
    @DisplayName("getChapterByCode - with empty code - should delegate to mapper")
    void getChapterByCode_withEmptyCode_shouldDelegateToMapper() {
        // Given
        String chapterCode = "";
        when(mapper.selectHSChapterByChapterCode(chapterCode)).thenReturn(Collections.emptyList());

        // When
        List<HSChapter> result = hsCodeDao.getChapterByCode(chapterCode);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).selectHSChapterByChapterCode(chapterCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"01", "02", "10", "99", "AB"})
    @DisplayName("getChapterByCode - parameterized codes - should delegate to mapper")
    void getChapterByCode_parameterizedCodes_shouldDelegateToMapper(String chapterCode) {
        // Given
        List<HSChapter> expectedChapters = createTestHSChapterList(1);
        when(mapper.selectHSChapterByChapterCode(chapterCode)).thenReturn(expectedChapters);

        // When
        List<HSChapter> result = hsCodeDao.getChapterByCode(chapterCode);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).selectHSChapterByChapterCode(chapterCode);
    }

    // ========== getAllSubChapters Tests ==========

    @Test
    @DisplayName("getAllSubChapters - should return list from mapper")
    void getAllSubChapters_shouldReturnListFromMapper() {
        // Given
        List<HSSubChapter> expectedSubChapters = createTestHSSubChapterList(8);
        when(mapper.selectAllHSSubChapter()).thenReturn(expectedSubChapters);

        // When
        List<HSSubChapter> result = hsCodeDao.getAllSubChapters();

        // Then
        assertNotNull(result);
        assertEquals(8, result.size());
        assertEquals(expectedSubChapters, result);
        verify(mapper, times(1)).selectAllHSSubChapter();
    }

    @Test
    @DisplayName("getAllSubChapters - with empty result - should return empty list")
    void getAllSubChapters_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(mapper.selectAllHSSubChapter()).thenReturn(Collections.emptyList());

        // When
        List<HSSubChapter> result = hsCodeDao.getAllSubChapters();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).selectAllHSSubChapter();
    }

    // ========== getSubChapterByCode Tests ==========

    @Test
    @DisplayName("getSubChapterByCode - with valid code - should return list from mapper")
    void getSubChapterByCode_withValidCode_shouldReturnListFromMapper() {
        // Given
        String subChapterCode = "0101";
        List<HSSubChapter> expectedSubChapters = createTestHSSubChapterList(1);
        when(mapper.selectHSSubChapterBySubChapterCode(subChapterCode)).thenReturn(expectedSubChapters);

        // When
        List<HSSubChapter> result = hsCodeDao.getSubChapterByCode(subChapterCode);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).selectHSSubChapterBySubChapterCode(subChapterCode);
    }

    @Test
    @DisplayName("getSubChapterByCode - with null code - should delegate to mapper")
    void getSubChapterByCode_withNullCode_shouldDelegateToMapper() {
        // Given
        String subChapterCode = null;
        when(mapper.selectHSSubChapterBySubChapterCode(subChapterCode)).thenReturn(Collections.emptyList());

        // When
        List<HSSubChapter> result = hsCodeDao.getSubChapterByCode(subChapterCode);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).selectHSSubChapterBySubChapterCode(subChapterCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0101", "0102", "1001", "9999"})
    @DisplayName("getSubChapterByCode - parameterized codes - should delegate to mapper")
    void getSubChapterByCode_parameterizedCodes_shouldDelegateToMapper(String subChapterCode) {
        // Given
        List<HSSubChapter> expectedSubChapters = createTestHSSubChapterList(1);
        when(mapper.selectHSSubChapterBySubChapterCode(subChapterCode)).thenReturn(expectedSubChapters);

        // When
        List<HSSubChapter> result = hsCodeDao.getSubChapterByCode(subChapterCode);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).selectHSSubChapterBySubChapterCode(subChapterCode);
    }

    // ========== getSubChapterByChapter Tests ==========

    @Test
    @DisplayName("getSubChapterByChapter - with valid chapter code - should return list from mapper")
    void getSubChapterByChapter_withValidChapterCode_shouldReturnListFromMapper() {
        // Given
        String chapterCode = "01";
        List<HSSubChapter> expectedSubChapters = createTestHSSubChapterList(3);
        when(mapper.selectHSSubChapterByChapterCode(chapterCode)).thenReturn(expectedSubChapters);

        // When
        List<HSSubChapter> result = hsCodeDao.getSubChapterByChapter(chapterCode);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(mapper, times(1)).selectHSSubChapterByChapterCode(chapterCode);
    }

    @Test
    @DisplayName("getSubChapterByChapter - with null chapter code - should delegate to mapper")
    void getSubChapterByChapter_withNullChapterCode_shouldDelegateToMapper() {
        // Given
        String chapterCode = null;
        when(mapper.selectHSSubChapterByChapterCode(chapterCode)).thenReturn(Collections.emptyList());

        // When
        List<HSSubChapter> result = hsCodeDao.getSubChapterByChapter(chapterCode);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).selectHSSubChapterByChapterCode(chapterCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"01", "02", "15", "99"})
    @DisplayName("getSubChapterByChapter - parameterized chapter codes - should delegate to mapper")
    void getSubChapterByChapter_parameterizedChapterCodes_shouldDelegateToMapper(String chapterCode) {
        // Given
        List<HSSubChapter> expectedSubChapters = createTestHSSubChapterList(2);
        when(mapper.selectHSSubChapterByChapterCode(chapterCode)).thenReturn(expectedSubChapters);

        // When
        List<HSSubChapter> result = hsCodeDao.getSubChapterByChapter(chapterCode);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).selectHSSubChapterByChapterCode(chapterCode);
    }

    // ========== getAllHSCodes Tests ==========

    @Test
    @DisplayName("getAllHSCodes - should return list from mapper")
    void getAllHSCodes_shouldReturnListFromMapper() {
        // Given
        List<HSCode> expectedCodes = createTestHSCodeList(10);
        when(mapper.selectAllHSCode()).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeDao.getAllHSCodes();

        // Then
        assertNotNull(result);
        assertEquals(10, result.size());
        assertEquals(expectedCodes, result);
        verify(mapper, times(1)).selectAllHSCode();
    }

    @Test
    @DisplayName("getAllHSCodes - with empty result - should return empty list")
    void getAllHSCodes_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(mapper.selectAllHSCode()).thenReturn(Collections.emptyList());

        // When
        List<HSCode> result = hsCodeDao.getAllHSCodes();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).selectAllHSCode();
    }

    // ========== getHSCodeByHSCode Tests ==========

    @Test
    @DisplayName("getHSCodeByHSCode - with valid code - should return list from mapper")
    void getHSCodeByHSCode_withValidCode_shouldReturnListFromMapper() {
        // Given
        String hsCode = "010121";
        List<HSCode> expectedCodes = createTestHSCodeList(1);
        when(mapper.selectHSCodeByCode(hsCode)).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeDao.getHSCodeByHSCode(hsCode);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper, times(1)).selectHSCodeByCode(hsCode);
    }

    @Test
    @DisplayName("getHSCodeByHSCode - with null code - should delegate to mapper")
    void getHSCodeByHSCode_withNullCode_shouldDelegateToMapper() {
        // Given
        String hsCode = null;
        when(mapper.selectHSCodeByCode(hsCode)).thenReturn(Collections.emptyList());

        // When
        List<HSCode> result = hsCodeDao.getHSCodeByHSCode(hsCode);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).selectHSCodeByCode(hsCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"010121", "020130", "151190", "999999"})
    @DisplayName("getHSCodeByHSCode - parameterized codes - should delegate to mapper")
    void getHSCodeByHSCode_parameterizedCodes_shouldDelegateToMapper(String hsCode) {
        // Given
        List<HSCode> expectedCodes = createTestHSCodeList(1);
        when(mapper.selectHSCodeByCode(hsCode)).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeDao.getHSCodeByHSCode(hsCode);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).selectHSCodeByCode(hsCode);
    }

    // ========== getHSCodeByHSSubChapterCode Tests ==========

    @Test
    @DisplayName("getHSCodeByHSSubChapterCode - with valid codes - should return list from mapper")
    void getHSCodeByHSSubChapterCode_withValidCodes_shouldReturnListFromMapper() {
        // Given
        String chapterCode = "01";
        String hsSubChapterCode = "0101";
        List<HSCode> expectedCodes = createTestHSCodeList(5);
        when(mapper.selectHSCodeBySubChapterCode(hsSubChapterCode)).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeDao.getHSCodeByHSSubChapterCode(chapterCode, hsSubChapterCode);

        // Then
        assertNotNull(result);
        assertEquals(5, result.size());
        verify(mapper, times(1)).selectHSCodeBySubChapterCode(hsSubChapterCode);
    }

    @Test
    @DisplayName("getHSCodeByHSSubChapterCode - with null subChapterCode - should delegate to mapper")
    void getHSCodeByHSSubChapterCode_withNullSubChapterCode_shouldDelegateToMapper() {
        // Given
        String chapterCode = "01";
        String hsSubChapterCode = null;
        when(mapper.selectHSCodeBySubChapterCode(hsSubChapterCode)).thenReturn(Collections.emptyList());

        // When
        List<HSCode> result = hsCodeDao.getHSCodeByHSSubChapterCode(chapterCode, hsSubChapterCode);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).selectHSCodeBySubChapterCode(hsSubChapterCode);
    }

    @ParameterizedTest
    @CsvSource({
        "01, 0101",
        "02, 0201",
        "15, 1511",
        "99, 9999"
    })
    @DisplayName("getHSCodeByHSSubChapterCode - parameterized combinations - should delegate to mapper")
    void getHSCodeByHSSubChapterCode_parameterizedCombinations_shouldDelegateToMapper(String chapterCode, String hsSubChapterCode) {
        // Given
        List<HSCode> expectedCodes = createTestHSCodeList(3);
        when(mapper.selectHSCodeBySubChapterCode(hsSubChapterCode)).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeDao.getHSCodeByHSSubChapterCode(chapterCode, hsSubChapterCode);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).selectHSCodeBySubChapterCode(hsSubChapterCode);
    }

    @Test
    @DisplayName("getHSCodeByHSSubChapterCode - should only use subChapterCode parameter")
    void getHSCodeByHSSubChapterCode_shouldOnlyUseSubChapterCodeParameter() {
        // Given
        String chapterCode = "01";
        String hsSubChapterCode = "0101";
        List<HSCode> expectedCodes = createTestHSCodeList(2);
        when(mapper.selectHSCodeBySubChapterCode(hsSubChapterCode)).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeDao.getHSCodeByHSSubChapterCode(chapterCode, hsSubChapterCode);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).selectHSCodeBySubChapterCode(hsSubChapterCode);
        // Note: chapterCode parameter is not used in the implementation
    }

    // ========== searchHS Tests ==========

    @Test
    @DisplayName("searchHS - with valid input - should add wildcards and return list from mapper")
    void searchHS_withValidInput_shouldAddWildcardsAndReturnListFromMapper() {
        // Given
        String input = "animal";
        List<HSCode> expectedCodes = createTestHSCodeList(3);
        when(mapper.searchHS("%" + input + "%")).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeDao.searchHS(input);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(mapper, times(1)).searchHS("%" + input + "%");
    }

    @Test
    @DisplayName("searchHS - should wrap input with percent signs")
    void searchHS_shouldWrapInputWithPercentSigns() {
        // Given
        String input = "test";
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        when(mapper.searchHS(anyString())).thenReturn(Collections.emptyList());

        // When
        hsCodeDao.searchHS(input);

        // Then
        verify(mapper, times(1)).searchHS(captor.capture());
        String capturedValue = captor.getValue();
        assertEquals("%test%", capturedValue);
    }

    @Test
    @DisplayName("searchHS - with empty string - should add wildcards")
    void searchHS_withEmptyString_shouldAddWildcards() {
        // Given
        String input = "";
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        when(mapper.searchHS(anyString())).thenReturn(Collections.emptyList());

        // When
        List<HSCode> result = hsCodeDao.searchHS(input);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).searchHS(captor.capture());
        assertEquals("%%", captor.getValue());
    }

    @Test
    @DisplayName("searchHS - with no results - should return empty list")
    void searchHS_withNoResults_shouldReturnEmptyList() {
        // Given
        String input = "NOMATCH";
        when(mapper.searchHS("%" + input + "%")).thenReturn(Collections.emptyList());

        // When
        List<HSCode> result = hsCodeDao.searchHS(input);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).searchHS("%" + input + "%");
    }

    @ParameterizedTest
    @ValueSource(strings = {"010", "animal", "live", "horse", "cattle"})
    @DisplayName("searchHS - parameterized inputs - should add wildcards and delegate to mapper")
    void searchHS_parameterizedInputs_shouldAddWildcardsAndDelegateToMapper(String input) {
        // Given
        List<HSCode> expectedCodes = createTestHSCodeList(2);
        when(mapper.searchHS("%" + input + "%")).thenReturn(expectedCodes);

        // When
        List<HSCode> result = hsCodeDao.searchHS(input);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).searchHS("%" + input + "%");
    }

    @Test
    @DisplayName("searchHS - with special characters - should add wildcards")
    void searchHS_withSpecialCharacters_shouldAddWildcards() {
        // Given
        String input = "test-123*";
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        when(mapper.searchHS(anyString())).thenReturn(Collections.emptyList());

        // When
        hsCodeDao.searchHS(input);

        // Then
        verify(mapper, times(1)).searchHS(captor.capture());
        assertEquals("%test-123*%", captor.getValue());
    }

    @Test
    @DisplayName("searchHS - exact return - should return exact mapper result")
    void searchHS_exactReturn_shouldReturnExactMapperResult() {
        // Given
        String input = "test";
        List<HSCode> mapperResult = createTestHSCodeList(4);
        when(mapper.searchHS("%" + input + "%")).thenReturn(mapperResult);

        // When
        List<HSCode> result = hsCodeDao.searchHS(input);

        // Then
        assertEquals(mapperResult, result);
        verify(mapper, times(1)).searchHS("%" + input + "%");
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
