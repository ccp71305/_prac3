package com.inttra.mercury.message.resources;

import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;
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

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("FormatResource - Unit Tests")
class FormatResourceUnitTest {

    @Mock
    private FormatDao formatDao;

    @InjectMocks
    private FormatResource resource;

    private Format testFormat1;
    private Format testFormat2;

    @BeforeEach
    void setUp() {
        testFormat1 = createTestFormat(1, "IFTMBF", "IFTMBF", "outbound", "EDIFACT");
        testFormat2 = createTestFormat(2, "IFTMIN", "IFTMIN", "inbound", "EDIFACT");
    }

    // Tests for getFormatById

    @Test
    @DisplayName("getFormatById - with valid id - should return format")
    void getFormatById_withValidId_shouldReturnFormat() {
        // Given
        int formatId = 1;
        when(formatDao.getFormatById(formatId)).thenReturn(testFormat1);

        // When
        Format result = resource.getFormatById(formatId);

        // Then
        assertNotNull(result);
        assertEquals(testFormat1, result);
        assertEquals(formatId, result.getId());
        assertEquals("IFTMBF", result.getCode());
        verify(formatDao, times(1)).getFormatById(formatId);
    }

    @Test
    @DisplayName("getFormatById - with non-existing id - should throw WebApplicationException with NOT_FOUND")
    void getFormatById_withNonExistingId_shouldThrowWebApplicationException() {
        // Given
        int formatId = 999;
        when(formatDao.getFormatById(formatId)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.getFormatById(formatId);
        });

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(formatDao, times(1)).getFormatById(formatId);
    }

    @Test
    @DisplayName("getFormatById - with null result from dao - should throw WebApplicationException")
    void getFormatById_withNullResult_shouldThrowWebApplicationException() {
        // Given
        int formatId = 5;
        when(formatDao.getFormatById(formatId)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.getFormatById(formatId);
        });

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(formatDao, times(1)).getFormatById(formatId);
    }

    @Test
    @DisplayName("getFormatById - with zero id - should handle gracefully")
    void getFormatById_withZeroId_shouldHandleGracefully() {
        // Given
        int formatId = 0;
        when(formatDao.getFormatById(formatId)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.getFormatById(formatId);
        });

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(formatDao, times(1)).getFormatById(formatId);
    }

    @Test
    @DisplayName("getFormatById - with negative id - should handle gracefully")
    void getFormatById_withNegativeId_shouldHandleGracefully() {
        // Given
        int formatId = -1;
        when(formatDao.getFormatById(formatId)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.getFormatById(formatId);
        });

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(formatDao, times(1)).getFormatById(formatId);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5, 10, 100, 999})
    @DisplayName("getFormatById - parameterized test with different ids - should return format when exists")
    void getFormatById_parameterizedTest_shouldReturnFormatWhenExists(int formatId) {
        // Given
        Format format = createTestFormat(formatId, "CODE" + formatId, "FORMAT" + formatId, "outbound", "XML");
        when(formatDao.getFormatById(formatId)).thenReturn(format);

        // When
        Format result = resource.getFormatById(formatId);

        // Then
        assertNotNull(result);
        assertEquals(formatId, result.getId());
        verify(formatDao, times(1)).getFormatById(formatId);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5, 10, 100, 999})
    @DisplayName("getFormatById - parameterized test with non-existing ids - should throw WebApplicationException")
    void getFormatById_parameterizedTestNonExisting_shouldThrowWebApplicationException(int formatId) {
        // Given
        when(formatDao.getFormatById(formatId)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.getFormatById(formatId);
        });

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(formatDao, times(1)).getFormatById(formatId);
    }

    @Test
    @DisplayName("getFormatById - with complete format data - should return all fields")
    void getFormatById_withCompleteData_shouldReturnAllFields() {
        // Given
        int formatId = 10;
        Format completeFormat = createCompleteFormat();
        when(formatDao.getFormatById(formatId)).thenReturn(completeFormat);

        // When
        Format result = resource.getFormatById(formatId);

        // Then
        assertNotNull(result);
        assertEquals(completeFormat.getId(), result.getId());
        assertEquals(completeFormat.getCode(), result.getCode());
        assertEquals(completeFormat.getFormat(), result.getFormat());
        assertEquals(completeFormat.getDirectionCode(), result.getDirectionCode());
        assertEquals(completeFormat.getEnvelopeCode(), result.getEnvelopeCode());
        verify(formatDao, times(1)).getFormatById(formatId);
    }

    @Test
    @DisplayName("getFormatById - multiple calls with same id - should call dao each time")
    void getFormatById_multipleCallsWithSameId_shouldCallDaoEachTime() {
        // Given
        int formatId = 1;
        when(formatDao.getFormatById(formatId)).thenReturn(testFormat1);

        // When
        resource.getFormatById(formatId);
        resource.getFormatById(formatId);
        resource.getFormatById(formatId);

        // Then
        verify(formatDao, times(3)).getFormatById(formatId);
    }

    // Tests for getAll

    @Test
    @DisplayName("getAll - should return all formats")
    void getAll_shouldReturnAllFormats() {
        // Given
        List<Format> expectedFormats = Arrays.asList(testFormat1, testFormat2);
        when(formatDao.getFormat()).thenReturn(expectedFormats);

        // When
        List<Format> result = resource.getAll();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(expectedFormats, result);
        verify(formatDao, times(1)).getFormat();
    }

    @Test
    @DisplayName("getAll - with empty list - should return empty list")
    void getAll_withEmptyList_shouldReturnEmptyList() {
        // Given
        when(formatDao.getFormat()).thenReturn(Collections.emptyList());

        // When
        List<Format> result = resource.getAll();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(formatDao, times(1)).getFormat();
    }

    @Test
    @DisplayName("getAll - with null result from dao - should throw WebApplicationException")
    void getAll_withNullResult_shouldThrowWebApplicationException() {
        // Given
        when(formatDao.getFormat()).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.getAll();
        });

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(formatDao, times(1)).getFormat();
    }

    @Test
    @DisplayName("getAll - with single format - should return list with one item")
    void getAll_withSingleFormat_shouldReturnListWithOneItem() {
        // Given
        List<Format> expectedFormats = Collections.singletonList(testFormat1);
        when(formatDao.getFormat()).thenReturn(expectedFormats);

        // When
        List<Format> result = resource.getAll();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testFormat1, result.get(0));
        verify(formatDao, times(1)).getFormat();
    }

    @Test
    @DisplayName("getAll - with multiple formats - should return full list")
    void getAll_withMultipleFormats_shouldReturnFullList() {
        // Given
        Format format3 = createTestFormat(3, "XML_BKG", "XML_BKG", "outbound", "XML");
        Format format4 = createTestFormat(4, "JSON_BKG", "JSON_BKG", "inbound", "JSON");
        List<Format> expectedFormats = Arrays.asList(testFormat1, testFormat2, format3, format4);
        when(formatDao.getFormat()).thenReturn(expectedFormats);

        // When
        List<Format> result = resource.getAll();

        // Then
        assertNotNull(result);
        assertEquals(4, result.size());
        assertEquals(expectedFormats, result);
        verify(formatDao, times(1)).getFormat();
    }

    @Test
    @DisplayName("getAll - multiple calls - should call dao each time")
    void getAll_multipleCalls_shouldCallDaoEachTime() {
        // Given
        List<Format> formats = Arrays.asList(testFormat1, testFormat2);
        when(formatDao.getFormat()).thenReturn(formats);

        // When
        resource.getAll();
        resource.getAll();

        // Then
        verify(formatDao, times(2)).getFormat();
    }

    @Test
    @DisplayName("getAll - with large list - should return all items")
    void getAll_withLargeList_shouldReturnAllItems() {
        // Given
        Format format3 = createTestFormat(3, "CODE3", "FORMAT3", "outbound", "XML");
        Format format4 = createTestFormat(4, "CODE4", "FORMAT4", "inbound", "JSON");
        Format format5 = createTestFormat(5, "CODE5", "FORMAT5", "outbound", "X12");
        Format format6 = createTestFormat(6, "CODE6", "FORMAT6", "inbound", "EDIFACT");
        List<Format> largeList = Arrays.asList(testFormat1, testFormat2, format3, format4, format5, format6);
        when(formatDao.getFormat()).thenReturn(largeList);

        // When
        List<Format> result = resource.getAll();

        // Then
        assertNotNull(result);
        assertEquals(6, result.size());
        assertEquals(largeList, result);
        verify(formatDao, times(1)).getFormat();
    }

    // Cross-method integration tests

    @Test
    @DisplayName("getFormatById and getAll - sequential calls - should work independently")
    void getFormatByIdAndGetAll_sequentialCalls_shouldWorkIndependently() {
        // Given
        when(formatDao.getFormatById(1)).thenReturn(testFormat1);
        when(formatDao.getFormat()).thenReturn(Arrays.asList(testFormat1, testFormat2));

        // When
        Format byId = resource.getFormatById(1);
        List<Format> all = resource.getAll();

        // Then
        assertNotNull(byId);
        assertNotNull(all);
        assertEquals(1, byId.getId());
        assertEquals(2, all.size());
        verify(formatDao, times(1)).getFormatById(1);
        verify(formatDao, times(1)).getFormat();
    }

    @Test
    @DisplayName("getFormatById - exception handling - should catch and rethrow")
    void getFormatById_exceptionHandling_shouldCatchAndRethrow() {
        // Given
        int formatId = 5;
        when(formatDao.getFormatById(formatId)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.getFormatById(formatId);
        });

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("getAll - exception handling - should catch and rethrow")
    void getAll_exceptionHandling_shouldCatchAndRethrow() {
        // Given
        when(formatDao.getFormat()).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.getAll();
        });

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    @DisplayName("constructor - should inject FormatDao dependency")
    void constructor_shouldInjectDependency() {
        // Given
        FormatDao mockDao = formatDao;

        // When
        FormatResource newResource = assertDoesNotThrow(() -> new FormatResource(mockDao));

        // Then
        assertNotNull(newResource);
    }

    @Test
    @DisplayName("getFormatById - with different format types - should handle all types")
    void getFormatById_withDifferentFormatTypes_shouldHandleAllTypes() {
        // Given
        Format edifactFormat = createTestFormat(1, "IFTMBF", "IFTMBF", "outbound", "EDIFACT");
        Format xmlFormat = createTestFormat(2, "XML_BK", "XML_BK", "outbound", "XML");
        Format jsonFormat = createTestFormat(3, "JSON_BK", "JSON_BK", "inbound", "JSON");

        when(formatDao.getFormatById(1)).thenReturn(edifactFormat);
        when(formatDao.getFormatById(2)).thenReturn(xmlFormat);
        when(formatDao.getFormatById(3)).thenReturn(jsonFormat);

        // When
        Format result1 = resource.getFormatById(1);
        Format result2 = resource.getFormatById(2);
        Format result3 = resource.getFormatById(3);

        // Then
        assertNotNull(result1);
        assertNotNull(result2);
        assertNotNull(result3);
        assertEquals("EDIFACT", result1.getEnvelopeCode());
        assertEquals("XML", result2.getEnvelopeCode());
        assertEquals("JSON", result3.getEnvelopeCode());
    }

    // Helper methods

    private Format createTestFormat(int id, String code, String format, String directionCode, String envelopeCode) {
        return Format.builder()
                .id(id)
                .code(code)
                .format(format)
                .directionCode(directionCode)
                .envelopeCode(envelopeCode)
                .contextCode("Booking Request")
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
