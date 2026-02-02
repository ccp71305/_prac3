package com.inttra.mercury.message.persistence;

import com.inttra.mercury.message.model.Format;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("FormatDao - Unit Tests")
class FormatDaoUnitTest {

    @Mock
    private FormatMapper formatMapper;

    @InjectMocks
    private FormatDao dao;

    private Format testFormat1;
    private Format testFormat2;
    private Format testFormat3;

    @BeforeEach
    void setUp() {
        testFormat1 = createTestFormat(1, "IFTMBF", "IFTMBF", "outbound", "EDIFACT", "Booking Request");
        testFormat2 = createTestFormat(2, "IFTMIN", "IFTMIN", "inbound", "EDIFACT", "Booking Confirmation");
        testFormat3 = createTestFormat(3, "XML_BKG", "XML_BKG", "outbound", "XML", "XML Booking");
    }

    // Tests for getFormatById

    @Test
    @DisplayName("getFormatById - with valid id - should return format")
    void getFormatById_withValidId_shouldReturnFormat() {
        // Given
        int formatId = 1;
        when(formatMapper.selectById(formatId)).thenReturn(testFormat1);

        // When
        Format result = dao.getFormatById(formatId);

        // Then
        assertNotNull(result);
        assertEquals(testFormat1, result);
        assertEquals(formatId, result.getId());
        assertEquals("IFTMBF", result.getCode());
        verify(formatMapper, times(1)).selectById(formatId);
    }

    @Test
    @DisplayName("getFormatById - with non-existing id - should return null")
    void getFormatById_withNonExistingId_shouldReturnNull() {
        // Given
        int formatId = 999;
        when(formatMapper.selectById(formatId)).thenReturn(null);

        // When
        Format result = dao.getFormatById(formatId);

        // Then
        assertNull(result);
        verify(formatMapper, times(1)).selectById(formatId);
    }

    @Test
    @DisplayName("getFormatById - with zero id - should not throw")
    void getFormatById_withZeroId_shouldNotThrow() {
        // Given
        int formatId = 0;
        when(formatMapper.selectById(formatId)).thenReturn(null);

        // When & Then
        assertDoesNotThrow(() -> {
            Format result = dao.getFormatById(formatId);
            assertNull(result);
        });
        verify(formatMapper, times(1)).selectById(formatId);
    }

    @Test
    @DisplayName("getFormatById - with negative id - should not throw")
    void getFormatById_withNegativeId_shouldNotThrow() {
        // Given
        int formatId = -1;
        when(formatMapper.selectById(formatId)).thenReturn(null);

        // When & Then
        assertDoesNotThrow(() -> {
            Format result = dao.getFormatById(formatId);
            assertNull(result);
        });
        verify(formatMapper, times(1)).selectById(formatId);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5, 10, 100, 999})
    @DisplayName("getFormatById - parameterized test with different ids - should call mapper")
    void getFormatById_parameterizedTest_shouldCallMapper(int formatId) {
        // Given
        Format format = createTestFormat(formatId, "CODE" + formatId, "FORMAT" + formatId, "outbound", "XML", "Context");
        when(formatMapper.selectById(formatId)).thenReturn(format);

        // When
        Format result = dao.getFormatById(formatId);

        // Then
        assertNotNull(result);
        assertEquals(formatId, result.getId());
        verify(formatMapper, times(1)).selectById(formatId);
    }

    @Test
    @DisplayName("getFormatById - with complete format data - should return all fields")
    void getFormatById_withCompleteData_shouldReturnAllFields() {
        // Given
        int formatId = 10;
        Format completeFormat = createCompleteFormat();
        when(formatMapper.selectById(formatId)).thenReturn(completeFormat);

        // When
        Format result = dao.getFormatById(formatId);

        // Then
        assertNotNull(result);
        assertEquals(completeFormat.getId(), result.getId());
        assertEquals(completeFormat.getCode(), result.getCode());
        assertEquals(completeFormat.getFormat(), result.getFormat());
        assertEquals(completeFormat.getDirectionCode(), result.getDirectionCode());
        assertEquals(completeFormat.getEnvelopeCode(), result.getEnvelopeCode());
        assertEquals(completeFormat.getContextCode(), result.getContextCode());
        assertEquals(completeFormat.getDescription(), result.getDescription());
        assertEquals(completeFormat.isGrouped(), result.isGrouped());
        assertEquals(completeFormat.isActive(), result.isActive());
        verify(formatMapper, times(1)).selectById(formatId);
    }

    @Test
    @DisplayName("getFormatById - multiple calls with same id - should call mapper each time")
    void getFormatById_multipleCallsWithSameId_shouldCallMapperEachTime() {
        // Given
        int formatId = 1;
        when(formatMapper.selectById(formatId)).thenReturn(testFormat1);

        // When
        dao.getFormatById(formatId);
        dao.getFormatById(formatId);
        dao.getFormatById(formatId);

        // Then
        verify(formatMapper, times(3)).selectById(formatId);
    }

    // Tests for getFormat

    @Test
    @DisplayName("getFormat - should return all formats")
    void getFormat_shouldReturnAllFormats() {
        // Given
        List<Format> expectedFormats = Arrays.asList(testFormat1, testFormat2, testFormat3);
        when(formatMapper.selectAll()).thenReturn(expectedFormats);

        // When
        List<Format> result = dao.getFormat();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(expectedFormats, result);
        verify(formatMapper, times(1)).selectAll();
    }

    @Test
    @DisplayName("getFormat - with empty result - should return empty list")
    void getFormat_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(formatMapper.selectAll()).thenReturn(Collections.emptyList());

        // When
        List<Format> result = dao.getFormat();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(formatMapper, times(1)).selectAll();
    }

    @Test
    @DisplayName("getFormat - with single format - should return list with one item")
    void getFormat_withSingleFormat_shouldReturnListWithOneItem() {
        // Given
        List<Format> expectedFormats = Collections.singletonList(testFormat1);
        when(formatMapper.selectAll()).thenReturn(expectedFormats);

        // When
        List<Format> result = dao.getFormat();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testFormat1, result.get(0));
        verify(formatMapper, times(1)).selectAll();
    }

    @Test
    @DisplayName("getFormat - with multiple formats - should return full list")
    void getFormat_withMultipleFormats_shouldReturnFullList() {
        // Given
        Format format4 = createTestFormat(4, "CODE4", "FORMAT4", "inbound", "JSON", "Context4");
        Format format5 = createTestFormat(5, "CODE5", "FORMAT5", "outbound", "X12", "Context5");
        List<Format> expectedFormats = Arrays.asList(testFormat1, testFormat2, testFormat3, format4, format5);
        when(formatMapper.selectAll()).thenReturn(expectedFormats);

        // When
        List<Format> result = dao.getFormat();

        // Then
        assertNotNull(result);
        assertEquals(5, result.size());
        assertEquals(expectedFormats, result);
        verify(formatMapper, times(1)).selectAll();
    }

    @Test
    @DisplayName("getFormat - multiple calls - should call mapper each time")
    void getFormat_multipleCalls_shouldCallMapperEachTime() {
        // Given
        when(formatMapper.selectAll()).thenReturn(Collections.emptyList());

        // When
        dao.getFormat();
        dao.getFormat();

        // Then
        verify(formatMapper, times(2)).selectAll();
    }

    // Tests for getOutboundFormat

    @Test
    @DisplayName("getOutboundFormat - should return outbound formats only")
    void getOutboundFormat_shouldReturnOutboundFormatsOnly() {
        // Given
        List<Format> outboundFormats = Arrays.asList(testFormat1, testFormat3);
        when(formatMapper.selectAllOutbound()).thenReturn(outboundFormats);

        // When
        List<Format> result = dao.getOutboundFormat();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(outboundFormats, result);
        result.forEach(format -> assertEquals("outbound", format.getDirectionCode()));
        verify(formatMapper, times(1)).selectAllOutbound();
    }

    @Test
    @DisplayName("getOutboundFormat - with empty result - should return empty list")
    void getOutboundFormat_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(formatMapper.selectAllOutbound()).thenReturn(Collections.emptyList());

        // When
        List<Format> result = dao.getOutboundFormat();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(formatMapper, times(1)).selectAllOutbound();
    }

    @Test
    @DisplayName("getOutboundFormat - with single format - should return list with one item")
    void getOutboundFormat_withSingleFormat_shouldReturnListWithOneItem() {
        // Given
        List<Format> outboundFormats = Collections.singletonList(testFormat1);
        when(formatMapper.selectAllOutbound()).thenReturn(outboundFormats);

        // When
        List<Format> result = dao.getOutboundFormat();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testFormat1, result.get(0));
        assertEquals("outbound", result.get(0).getDirectionCode());
        verify(formatMapper, times(1)).selectAllOutbound();
    }

    @Test
    @DisplayName("getOutboundFormat - with multiple outbound formats - should return full list")
    void getOutboundFormat_withMultipleOutboundFormats_shouldReturnFullList() {
        // Given
        Format format4 = createTestFormat(4, "OUT1", "OUTBOUND1", "outbound", "XML", "Context");
        Format format5 = createTestFormat(5, "OUT2", "OUTBOUND2", "outbound", "JSON", "Context");
        List<Format> outboundFormats = Arrays.asList(testFormat1, testFormat3, format4, format5);
        when(formatMapper.selectAllOutbound()).thenReturn(outboundFormats);

        // When
        List<Format> result = dao.getOutboundFormat();

        // Then
        assertNotNull(result);
        assertEquals(4, result.size());
        assertEquals(outboundFormats, result);
        result.forEach(format -> assertEquals("outbound", format.getDirectionCode()));
        verify(formatMapper, times(1)).selectAllOutbound();
    }

    @Test
    @DisplayName("getOutboundFormat - multiple calls - should call mapper each time")
    void getOutboundFormat_multipleCalls_shouldCallMapperEachTime() {
        // Given
        when(formatMapper.selectAllOutbound()).thenReturn(Collections.emptyList());

        // When
        dao.getOutboundFormat();
        dao.getOutboundFormat();
        dao.getOutboundFormat();

        // Then
        verify(formatMapper, times(3)).selectAllOutbound();
    }

    // Tests for getInboundFormat

    @Test
    @DisplayName("getInboundFormat - should return inbound formats only")
    void getInboundFormat_shouldReturnInboundFormatsOnly() {
        // Given
        List<Format> inboundFormats = Collections.singletonList(testFormat2);
        when(formatMapper.selectAllInbound()).thenReturn(inboundFormats);

        // When
        List<Format> result = dao.getInboundFormat();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(inboundFormats, result);
        assertEquals("inbound", result.get(0).getDirectionCode());
        verify(formatMapper, times(1)).selectAllInbound();
    }

    @Test
    @DisplayName("getInboundFormat - with empty result - should return empty list")
    void getInboundFormat_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(formatMapper.selectAllInbound()).thenReturn(Collections.emptyList());

        // When
        List<Format> result = dao.getInboundFormat();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(formatMapper, times(1)).selectAllInbound();
    }

    @Test
    @DisplayName("getInboundFormat - with single format - should return list with one item")
    void getInboundFormat_withSingleFormat_shouldReturnListWithOneItem() {
        // Given
        List<Format> inboundFormats = Collections.singletonList(testFormat2);
        when(formatMapper.selectAllInbound()).thenReturn(inboundFormats);

        // When
        List<Format> result = dao.getInboundFormat();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testFormat2, result.get(0));
        assertEquals("inbound", result.get(0).getDirectionCode());
        verify(formatMapper, times(1)).selectAllInbound();
    }

    @Test
    @DisplayName("getInboundFormat - with multiple inbound formats - should return full list")
    void getInboundFormat_withMultipleInboundFormats_shouldReturnFullList() {
        // Given
        Format format4 = createTestFormat(4, "IN1", "INBOUND1", "inbound", "XML", "Context");
        Format format5 = createTestFormat(5, "IN2", "INBOUND2", "inbound", "JSON", "Context");
        Format format6 = createTestFormat(6, "IN3", "INBOUND3", "inbound", "EDIFACT", "Context");
        List<Format> inboundFormats = Arrays.asList(testFormat2, format4, format5, format6);
        when(formatMapper.selectAllInbound()).thenReturn(inboundFormats);

        // When
        List<Format> result = dao.getInboundFormat();

        // Then
        assertNotNull(result);
        assertEquals(4, result.size());
        assertEquals(inboundFormats, result);
        result.forEach(format -> assertEquals("inbound", format.getDirectionCode()));
        verify(formatMapper, times(1)).selectAllInbound();
    }

    @Test
    @DisplayName("getInboundFormat - multiple calls - should call mapper each time")
    void getInboundFormat_multipleCalls_shouldCallMapperEachTime() {
        // Given
        when(formatMapper.selectAllInbound()).thenReturn(Collections.emptyList());

        // When
        dao.getInboundFormat();
        dao.getInboundFormat();

        // Then
        verify(formatMapper, times(2)).selectAllInbound();
    }

    // Cross-method tests

    @Test
    @DisplayName("all methods - mixed calls - should call appropriate mappers")
    void allMethods_mixedCalls_shouldCallAppropriateMappers() {
        // Given
        when(formatMapper.selectById(1)).thenReturn(testFormat1);
        when(formatMapper.selectAll()).thenReturn(Arrays.asList(testFormat1, testFormat2));
        when(formatMapper.selectAllOutbound()).thenReturn(Collections.singletonList(testFormat1));
        when(formatMapper.selectAllInbound()).thenReturn(Collections.singletonList(testFormat2));

        // When
        Format byId = dao.getFormatById(1);
        List<Format> all = dao.getFormat();
        List<Format> outbound = dao.getOutboundFormat();
        List<Format> inbound = dao.getInboundFormat();

        // Then
        assertNotNull(byId);
        assertNotNull(all);
        assertNotNull(outbound);
        assertNotNull(inbound);
        verify(formatMapper, times(1)).selectById(1);
        verify(formatMapper, times(1)).selectAll();
        verify(formatMapper, times(1)).selectAllOutbound();
        verify(formatMapper, times(1)).selectAllInbound();
    }

    @Test
    @DisplayName("getFormat vs directional methods - should return consistent data types")
    void getFormat_vsDirectionalMethods_shouldReturnConsistentDataTypes() {
        // Given
        List<Format> allFormats = Arrays.asList(testFormat1, testFormat2, testFormat3);
        List<Format> outboundFormats = Arrays.asList(testFormat1, testFormat3);
        List<Format> inboundFormats = Collections.singletonList(testFormat2);

        when(formatMapper.selectAll()).thenReturn(allFormats);
        when(formatMapper.selectAllOutbound()).thenReturn(outboundFormats);
        when(formatMapper.selectAllInbound()).thenReturn(inboundFormats);

        // When
        List<Format> all = dao.getFormat();
        List<Format> outbound = dao.getOutboundFormat();
        List<Format> inbound = dao.getInboundFormat();

        // Then
        assertEquals(3, all.size());
        assertEquals(2, outbound.size());
        assertEquals(1, inbound.size());
        assertTrue(outbound.stream().allMatch(f -> "outbound".equals(f.getDirectionCode())));
        assertTrue(inbound.stream().allMatch(f -> "inbound".equals(f.getDirectionCode())));
    }

    // Helper methods

    private Format createTestFormat(int id, String code, String format, String directionCode, 
                                   String envelopeCode, String contextCode) {
        return Format.builder()
                .id(id)
                .code(code)
                .format(format)
                .directionCode(directionCode)
                .envelopeCode(envelopeCode)
                .contextCode(contextCode)
                .description("Description for " + format)
                .envelopeVersion("1.0")
                .inttraVersion("V1")
                .grouped(false)
                .active(true)
                .createdDateUtc(new Date())
                .createdBy("testUser")
                .lastModifiedDateUtc(new Date())
                .lastModifiedBy("testUser")
                .build();
    }

    private Format createCompleteFormat() {
        return Format.builder()
                .id(999)
                .code("COMPLETE_CODE")
                .format("COMPLETE_FORMAT")
                .directionCode("outbound")
                .envelopeCode("XML")
                .contextCode("CompleteContext")
                .description("Complete Format Description")
                .envelopeVersion("2.0")
                .inttraVersion("V2")
                .grouped(true)
                .active(true)
                .createdDateUtc(new Date())
                .createdBy("completeUser")
                .lastModifiedDateUtc(new Date())
                .lastModifiedBy("completeModifier")
                .build();
    }
}
