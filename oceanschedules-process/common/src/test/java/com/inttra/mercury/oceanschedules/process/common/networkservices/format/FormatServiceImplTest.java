package com.inttra.mercury.oceanschedules.process.common.networkservices.format;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.model.Format;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;
import java.util.concurrent.ExecutionException;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class FormatServiceImplTest {

    @Mock
    private NetworkServiceClient networkServiceClient;

    private ServiceDefinition formatServiceDefinition;
    private FormatServiceImpl formatService;

    private static final String FORMAT_SERVICE_URI = "https://format.example.com/api";
    private static final String FORMAT_ID_1 = "format-123";
    private static final String FORMAT_ID_2 = "format-456";

    @Before
    public void setUp() {
        formatServiceDefinition = new ServiceDefinition();
        formatServiceDefinition.setName("format");
        formatServiceDefinition.setUri(FORMAT_SERVICE_URI);

        formatService = new FormatServiceImpl(formatServiceDefinition, networkServiceClient);
    }

    // ===== Constructor Tests =====

    @Test
    public void testConstructor_InitializesCorrectly() {
        // Arrange & Act
        FormatServiceImpl service = new FormatServiceImpl(formatServiceDefinition, networkServiceClient);

        // Assert
        assertNotNull(service);
    }

    @Test
    public void testConstructor_WithDifferentServiceDefinition() {
        // Arrange
        ServiceDefinition customDefinition = new ServiceDefinition();
        customDefinition.setName("custom-format");
        customDefinition.setUri("https://custom-format.example.com");

        // Act
        FormatServiceImpl service = new FormatServiceImpl(customDefinition, networkServiceClient);

        // Assert
        assertNotNull(service);
    }

    // ===== findFormat Success Tests =====

    @Test
    public void testFindFormat_Success_ReturnsFormat() {
        // Arrange
        Format expectedFormat = createFormat(FORMAT_ID_1, "FORMAT_CODE", "EDI");
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_1),
            isNull(),
            eq(Format.class)
        )).thenReturn(expectedFormat);

        // Act
        Optional<Format> result = formatService.findFormat(FORMAT_ID_1);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(expectedFormat, result.get());
        assertEquals(FORMAT_ID_1, result.get().getId());
        assertEquals("FORMAT_CODE", result.get().getCode());
        verify(networkServiceClient, times(1)).get(anyString(), isNull(), eq(Format.class));
    }

    @Test
    public void testFindFormat_NotFound_ReturnsEmptyOptional() {
        // Arrange
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_1),
            isNull(),
            eq(Format.class)
        )).thenReturn(null);

        // Act
        Optional<Format> result = formatService.findFormat(FORMAT_ID_1);

        // Assert
        assertFalse(result.isPresent());
        verify(networkServiceClient, times(1)).get(anyString(), isNull(), eq(Format.class));
    }

    @Test
    public void testFindFormat_WithDifferentIds_MakesCorrectCalls() {
        // Arrange
        Format format1 = createFormat(FORMAT_ID_1, "CODE1", "EDI");
        Format format2 = createFormat(FORMAT_ID_2, "CODE2", "XML");
        
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_1),
            isNull(),
            eq(Format.class)
        )).thenReturn(format1);
        
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_2),
            isNull(),
            eq(Format.class)
        )).thenReturn(format2);

        // Act
        Optional<Format> result1 = formatService.findFormat(FORMAT_ID_1);
        Optional<Format> result2 = formatService.findFormat(FORMAT_ID_2);

        // Assert
        assertTrue(result1.isPresent());
        assertTrue(result2.isPresent());
        assertEquals(FORMAT_ID_1, result1.get().getId());
        assertEquals(FORMAT_ID_2, result2.get().getId());
        verify(networkServiceClient).get(eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_1), isNull(), eq(Format.class));
        verify(networkServiceClient).get(eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_2), isNull(), eq(Format.class));
    }

    // ===== Cache Tests =====

    @Test
    public void testFindFormat_CachesResult_SecondCallDoesNotHitNetwork() {
        // Arrange
        Format expectedFormat = createFormat(FORMAT_ID_1, "FORMAT_CODE", "EDI");
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_1),
            isNull(),
            eq(Format.class)
        )).thenReturn(expectedFormat);

        // Act - First call
        Optional<Format> result1 = formatService.findFormat(FORMAT_ID_1);
        // Act - Second call (should use cache)
        Optional<Format> result2 = formatService.findFormat(FORMAT_ID_1);

        // Assert
        assertTrue(result1.isPresent());
        assertTrue(result2.isPresent());
        assertEquals(result1.get(), result2.get());
        // Verify network call was made only once
        verify(networkServiceClient, times(1)).get(anyString(), isNull(), eq(Format.class));
    }

    @Test
    public void testFindFormat_CachesEmptyResult() {
        // Arrange
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_1),
            isNull(),
            eq(Format.class)
        )).thenReturn(null);

        // Act - First call
        Optional<Format> result1 = formatService.findFormat(FORMAT_ID_1);
        // Act - Second call (should use cache)
        Optional<Format> result2 = formatService.findFormat(FORMAT_ID_1);

        // Assert
        assertFalse(result1.isPresent());
        assertFalse(result2.isPresent());
        // Verify network call was made only once (empty result is also cached)
        verify(networkServiceClient, times(1)).get(anyString(), isNull(), eq(Format.class));
    }

    @Test
    public void testFindFormat_DifferentIds_CachedSeparately() {
        // Arrange
        Format format1 = createFormat(FORMAT_ID_1, "CODE1", "EDI");
        Format format2 = createFormat(FORMAT_ID_2, "CODE2", "XML");
        
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_1),
            isNull(),
            eq(Format.class)
        )).thenReturn(format1);
        
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_2),
            isNull(),
            eq(Format.class)
        )).thenReturn(format2);

        // Act - First calls
        Optional<Format> result1First = formatService.findFormat(FORMAT_ID_1);
        Optional<Format> result2First = formatService.findFormat(FORMAT_ID_2);
        // Act - Second calls (should use cache)
        Optional<Format> result1Second = formatService.findFormat(FORMAT_ID_1);
        Optional<Format> result2Second = formatService.findFormat(FORMAT_ID_2);

        // Assert
        assertTrue(result1First.isPresent());
        assertTrue(result2First.isPresent());
        assertEquals(result1First.get(), result1Second.get());
        assertEquals(result2First.get(), result2Second.get());
        // Each ID should be called only once
        verify(networkServiceClient, times(1)).get(eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_1), isNull(), eq(Format.class));
        verify(networkServiceClient, times(1)).get(eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_2), isNull(), eq(Format.class));
    }

    // ===== Exception Handling Tests =====

    @Test(expected = RuntimeException.class)
    public void testFindFormat_NetworkException_ThrowsRuntimeException() {
        // Arrange
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_1),
            isNull(),
            eq(Format.class)
        )).thenThrow(new RuntimeException("Network error"));

        // Act
        formatService.findFormat(FORMAT_ID_1);

        // Assert - exception expected
    }

    @Test(expected = RuntimeException.class)
    public void testFindFormat_ServiceUnavailable_ThrowsRuntimeException() {
        // Arrange
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_1),
            isNull(),
            eq(Format.class)
        )).thenThrow(new RuntimeException("Service unavailable"));

        // Act
        formatService.findFormat(FORMAT_ID_1);

        // Assert - exception expected
    }

    // ===== Edge Cases =====

    @Test(expected = NullPointerException.class)
    public void testFindFormat_WithNullId() {
        // Act - NPE thrown by Guava cache before mock is used
        formatService.findFormat(null);

        // Assert - exception expected
    }

    @Test
    public void testFindFormat_WithEmptyId() {
        // Arrange
        String emptyId = "";
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + emptyId),
            isNull(),
            eq(Format.class)
        )).thenReturn(null);

        // Act
        Optional<Format> result = formatService.findFormat(emptyId);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testFindFormat_WithSpecialCharactersInId() {
        // Arrange
        String specialId = "format-123-456_test@domain";
        Format expectedFormat = createFormat(specialId, "SPECIAL_CODE", "EDI");
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + specialId),
            isNull(),
            eq(Format.class)
        )).thenReturn(expectedFormat);

        // Act
        Optional<Format> result = formatService.findFormat(specialId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(specialId, result.get().getId());
    }

    @Test
    public void testFindFormat_WithNumericId() {
        // Arrange
        String numericId = "12345";
        Format expectedFormat = createFormat(numericId, "NUMERIC_CODE", "EDI");
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + numericId),
            isNull(),
            eq(Format.class)
        )).thenReturn(expectedFormat);

        // Act
        Optional<Format> result = formatService.findFormat(numericId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(numericId, result.get().getId());
    }

    @Test
    public void testFindFormat_WithLongId() {
        // Arrange
        String longId = "format-" + "a".repeat(100);
        Format expectedFormat = createFormat(longId, "LONG_CODE", "EDI");
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + longId),
            isNull(),
            eq(Format.class)
        )).thenReturn(expectedFormat);

        // Act
        Optional<Format> result = formatService.findFormat(longId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(longId, result.get().getId());
    }

    // ===== URL Construction Tests =====

    @Test
    public void testFindFormat_ConstructsCorrectUrl() {
        // Arrange
        Format expectedFormat = createFormat(FORMAT_ID_1, "FORMAT_CODE", "EDI");
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_1),
            isNull(),
            eq(Format.class)
        )).thenReturn(expectedFormat);

        // Act
        formatService.findFormat(FORMAT_ID_1);

        // Assert
        verify(networkServiceClient).get(
            eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_1),
            isNull(),
            eq(Format.class)
        );
    }

    @Test
    public void testFindFormat_WithTrailingSlashInUri_ConstructsCorrectUrl() {
        // Arrange
        ServiceDefinition definitionWithSlash = new ServiceDefinition();
        definitionWithSlash.setName("format");
        definitionWithSlash.setUri(FORMAT_SERVICE_URI + "/");
        
        FormatServiceImpl serviceWithSlash = new FormatServiceImpl(definitionWithSlash, networkServiceClient);
        
        Format expectedFormat = createFormat(FORMAT_ID_1, "FORMAT_CODE", "EDI");
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + "/" + FORMAT_ID_1),
            isNull(),
            eq(Format.class)
        )).thenReturn(expectedFormat);

        // Act
        serviceWithSlash.findFormat(FORMAT_ID_1);

        // Assert
        verify(networkServiceClient).get(
            eq(FORMAT_SERVICE_URI + "/" + "/" + FORMAT_ID_1),
            isNull(),
            eq(Format.class)
        );
    }

    // ===== Interface Implementation Tests =====

    @Test
    public void testImplementsFormatServiceInterface() {
        // Assert
        assertTrue(formatService instanceof FormatService);
    }

    // ===== Format Object Tests =====

    @Test
    public void testFindFormat_ReturnsCompleteFormatObject() {
        // Arrange
        Format expectedFormat = createCompleteFormat(FORMAT_ID_1);
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_1),
            isNull(),
            eq(Format.class)
        )).thenReturn(expectedFormat);

        // Act
        Optional<Format> result = formatService.findFormat(FORMAT_ID_1);

        // Assert
        assertTrue(result.isPresent());
        Format actualFormat = result.get();
        assertEquals(FORMAT_ID_1, actualFormat.getId());
        assertEquals("TEST_CODE", actualFormat.getCode());
        assertEquals("EDI", actualFormat.getFormat());
        assertEquals("INBOUND", actualFormat.getDirectionCode());
        assertEquals("ENV_CODE", actualFormat.getEnvelopeCode());
        assertEquals("CTX_CODE", actualFormat.getContextCode());
        assertEquals("Test Description", actualFormat.getDescription());
        assertEquals("1.0", actualFormat.getEnvelopeVersion());
        assertEquals("2.0", actualFormat.getInttraVersion());
        assertTrue(actualFormat.getGrouped());
        assertTrue(actualFormat.getActive());
        assertEquals("admin", actualFormat.getCreatedBy());
        assertEquals("admin", actualFormat.getLastModifiedBy());
    }

    @Test
    public void testFindFormat_ReturnsFormatWithNullFields() {
        // Arrange
        Format formatWithNulls = new Format();
        formatWithNulls.setId(FORMAT_ID_1);
        // All other fields are null
        
        when(networkServiceClient.get(
            eq(FORMAT_SERVICE_URI + "/" + FORMAT_ID_1),
            isNull(),
            eq(Format.class)
        )).thenReturn(formatWithNulls);

        // Act
        Optional<Format> result = formatService.findFormat(FORMAT_ID_1);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(FORMAT_ID_1, result.get().getId());
        assertNull(result.get().getCode());
        assertNull(result.get().getFormat());
    }

    // ===== Multiple Calls Tests =====

    @Test
    public void testFindFormat_MultipleDifferentIds_AllCachedIndependently() {
        // Arrange
        String id1 = "format-1";
        String id2 = "format-2";
        String id3 = "format-3";
        
        Format format1 = createFormat(id1, "CODE1", "EDI");
        Format format2 = createFormat(id2, "CODE2", "XML");
        Format format3 = createFormat(id3, "CODE3", "JSON");
        
        when(networkServiceClient.get(eq(FORMAT_SERVICE_URI + "/" + id1), isNull(), eq(Format.class))).thenReturn(format1);
        when(networkServiceClient.get(eq(FORMAT_SERVICE_URI + "/" + id2), isNull(), eq(Format.class))).thenReturn(format2);
        when(networkServiceClient.get(eq(FORMAT_SERVICE_URI + "/" + id3), isNull(), eq(Format.class))).thenReturn(format3);

        // Act - First round of calls
        formatService.findFormat(id1);
        formatService.findFormat(id2);
        formatService.findFormat(id3);
        
        // Act - Second round of calls (should use cache)
        formatService.findFormat(id1);
        formatService.findFormat(id2);
        formatService.findFormat(id3);

        // Assert - Each ID should be called only once
        verify(networkServiceClient, times(1)).get(eq(FORMAT_SERVICE_URI + "/" + id1), isNull(), eq(Format.class));
        verify(networkServiceClient, times(1)).get(eq(FORMAT_SERVICE_URI + "/" + id2), isNull(), eq(Format.class));
        verify(networkServiceClient, times(1)).get(eq(FORMAT_SERVICE_URI + "/" + id3), isNull(), eq(Format.class));
        verify(networkServiceClient, times(3)).get(anyString(), isNull(), eq(Format.class));
    }

    // ===== Helper Methods =====

    private Format createFormat(String id, String code, String format) {
        Format f = new Format();
        f.setId(id);
        f.setCode(code);
        f.setFormat(format);
        f.setActive(true);
        return f;
    }

    private Format createCompleteFormat(String id) {
        Format f = new Format();
        f.setId(id);
        f.setCode("TEST_CODE");
        f.setFormat("EDI");
        f.setDirectionCode("INBOUND");
        f.setEnvelopeCode("ENV_CODE");
        f.setContextCode("CTX_CODE");
        f.setDescription("Test Description");
        f.setEnvelopeVersion("1.0");
        f.setInttraVersion("2.0");
        f.setGrouped(true);
        f.setActive(true);
        f.setCreatedBy("admin");
        f.setCreatedDateUtc("2025-01-01 00:00:00");
        f.setLastModifiedBy("admin");
        f.setLastModifiedDateUtc("2025-01-01 00:00:00");
        return f;
    }
}
