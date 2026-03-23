package com.inttra.mercury.audittrail.resource;

import com.inttra.mercury.audittrail.model.AuditTrails;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuditTrailResourceUnitTest {

    private static final String ENTITY_ID_PATTERN =
            "^([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}|[1-9][0-9]*)$";

    @InjectMocks
    private AuditTrailResource uut;

    @Mock
    private AuditTrailService auditTrailService;

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void findAuditTrails_returnsOrDoesNotThrow() {
        when(auditTrailService.findAuditTrails(any(), anyString(), anyInt(), anyInt())).thenReturn(
            AuditTrails.builder().total(0).batchsize(0).results(Collections.emptyList()).build()
        );
        assertDoesNotThrow(() -> { var result = uut.findAuditTrails("User", "1", 0, 0); });
    }

    @ParameterizedTest
    @ValueSource(strings = { "User", "NetworkParticipant", "Alias" })
    void findAuditTrails_stringBranch1(String val) {
        when(auditTrailService.findAuditTrails(any(), anyString(), anyInt(), anyInt())).thenReturn(
            AuditTrails.builder().total(0).batchsize(0).results(Collections.emptyList()).build()
        );
        assertDoesNotThrow(() -> { var r = uut.findAuditTrails(val, "1", 0, 0); });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    void findAuditTrails_stringBranch2(String val) {
        when(auditTrailService.findAuditTrails(any(), anyString(), anyInt(), anyInt())).thenReturn(
            AuditTrails.builder().total(0).batchsize(0).results(Collections.emptyList()).build()
        );
        assertDoesNotThrow(() -> { var r = uut.findAuditTrails("User", val, 0, 0); });
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1 })
    void findAuditTrails_intBranch1(int val) {
        when(auditTrailService.findAuditTrails(any(), anyString(), anyInt(), anyInt())).thenReturn(
            AuditTrails.builder().total(0).batchsize(0).results(Collections.emptyList()).build()
        );
        assertDoesNotThrow(() -> { var r = uut.findAuditTrails("User", "1", val, 0); });
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1 })
    void findAuditTrails_intBranch2(int val) {
        when(auditTrailService.findAuditTrails(any(), anyString(), anyInt(), anyInt())).thenReturn(
            AuditTrails.builder().total(0).batchsize(0).results(Collections.emptyList()).build()
        );
        assertDoesNotThrow(() -> { var r = uut.findAuditTrails("User", "1", 0, val); });
    }



    // ---------------------------------------------------------------------------
    // Regex pattern correctness — valid UUID values
    // ---------------------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {
            "550e8400-e29b-41d4-a716-446655440000",
            "00000000-0000-0000-0000-000000000000",
            "FFFFFFFF-FFFF-FFFF-FFFF-FFFFFFFFFFFF",
            "ffffffff-ffff-ffff-ffff-ffffffffffff",
            "A1B2C3D4-e5f6-7890-abcd-EF1234567890",
            "12345678-1234-1234-1234-123456789abc"
    })
    @DisplayName("entityId pattern - valid UUID - should match")
    void entityIdPattern_validUuid_shouldMatch(String entityId) {
        assertTrue(Pattern.matches(ENTITY_ID_PATTERN, entityId),
                "Expected UUID '" + entityId + "' to match the entityId pattern");
    }

    // ---------------------------------------------------------------------------
    // Regex pattern correctness — valid positive integer values
    // ---------------------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {
            "1",
            "9",
            "10",
            "100",
            "99999",
            "1000000",
            "123456789"
    })
    @DisplayName("entityId pattern - valid positive integer - should match")
    void entityIdPattern_validPositiveInteger_shouldMatch(String entityId) {
        assertTrue(Pattern.matches(ENTITY_ID_PATTERN, entityId),
                "Expected positive integer '" + entityId + "' to match the entityId pattern");
    }

    // ---------------------------------------------------------------------------
    // Regex pattern correctness — invalid values (should NOT match)
    // ---------------------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {
            "0",                                         // zero is not allowed
            "01",                                        // leading zero not allowed
            "00123",                                     // leading zero not allowed
            "-1",                                        // negative integer
            "-100",                                      // negative integer
            "",                                          // empty string
            " ",                                         // whitespace only
            "abc",                                       // non-hex, non-integer
            "12345678-1234-1234-1234-12345678901",       // UUID too short (last segment)
            "12345678-1234-1234-1234-1234567890123",     // UUID too long (last segment)
            "12345678-1234-1234-1234",                   // incomplete UUID (missing segment)
            "GGGGGGGG-FFFF-FFFF-FFFF-FFFFFFFFFFFF",     // invalid hex chars 'G'
            "550e8400_e29b_41d4_a716_446655440000",     // underscores instead of hyphens
            "550e8400e29b41d4a716446655440000",          // UUID without hyphens
            "1.5",                                       // decimal number
            "1 2"                                        // integer with space
    })
    @DisplayName("entityId pattern - invalid value - should not match")
    void entityIdPattern_invalidValue_shouldNotMatch(String entityId) {
        assertFalse(Pattern.matches(ENTITY_ID_PATTERN, entityId),
                "Expected '" + entityId + "' to NOT match the entityId pattern");
    }

    // ---------------------------------------------------------------------------
    // findAuditTrails — called with valid UUID entityId
    // ---------------------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {
            "550e8400-e29b-41d4-a716-446655440000",
            "FFFFFFFF-FFFF-FFFF-FFFF-FFFFFFFFFFFF",
            "ffffffff-ffff-ffff-ffff-ffffffffffff",
            "12345678-1234-1234-1234-123456789abc"
    })
    @DisplayName("findAuditTrails - valid UUID entityId - should return result without throwing")
    void findAuditTrails_validUuidEntityId_shouldReturnResult(String entityId) {
        when(auditTrailService.findAuditTrails(any(), anyString(), anyInt(), anyInt()))
                .thenReturn(buildEmptyAuditTrails());

        var result = assertDoesNotThrow(() -> uut.findAuditTrails("User", entityId, 10, 0));

        assertNotNull(result);
        verify(auditTrailService, times(1)).findAuditTrails(any(), anyString(), anyInt(), anyInt());
    }

    // ---------------------------------------------------------------------------
    // findAuditTrails — called with valid positive integer entityId
    // ---------------------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {
            "1",
            "42",
            "1000",
            "99999999"
    })
    @DisplayName("findAuditTrails - valid positive integer entityId - should return result without throwing")
    void findAuditTrails_validPositiveIntegerEntityId_shouldReturnResult(String entityId) {
        when(auditTrailService.findAuditTrails(any(), anyString(), anyInt(), anyInt()))
                .thenReturn(buildEmptyAuditTrails());

        var result = assertDoesNotThrow(() -> uut.findAuditTrails("User", entityId, 10, 0));

        assertNotNull(result);
        verify(auditTrailService, times(1)).findAuditTrails(any(), anyString(), anyInt(), anyInt());
    }

    // ---------------------------------------------------------------------------
    // findAuditTrails — boundary batchSize and offset values with valid entityId
    // ---------------------------------------------------------------------------

    @Test
    @DisplayName("findAuditTrails - valid UUID entityId with zero batchSize and offset - should not throw")
    void findAuditTrails_validUuidEntityId_zeroBatchSizeAndOffset_shouldNotThrow() {
        when(auditTrailService.findAuditTrails(any(), anyString(), anyInt(), anyInt()))
                .thenReturn(buildEmptyAuditTrails());

        assertDoesNotThrow(() ->
                uut.findAuditTrails("User", "550e8400-e29b-41d4-a716-446655440000", 0, 0));
    }

    @Test
    @DisplayName("findAuditTrails - valid UUID entityId with positive batchSize and offset - should not throw")
    void findAuditTrails_validUuidEntityId_positiveBatchSizeAndOffset_shouldNotThrow() {
        when(auditTrailService.findAuditTrails(any(), anyString(), anyInt(), anyInt()))
                .thenReturn(buildEmptyAuditTrails());

        assertDoesNotThrow(() ->
                uut.findAuditTrails("NetworkParticipant", "550e8400-e29b-41d4-a716-446655440000", 25, 50));
    }

    @Test
    @DisplayName("findAuditTrails - valid positive integer entityId with various entityTypes - should not throw")
    void findAuditTrails_validIntegerEntityId_variousEntityTypes_shouldNotThrow() {
        when(auditTrailService.findAuditTrails(any(), anyString(), anyInt(), anyInt()))
                .thenReturn(buildEmptyAuditTrails());

        assertDoesNotThrow(() -> uut.findAuditTrails("User", "123", 10, 0));
        assertDoesNotThrow(() -> uut.findAuditTrails("Alias", "456", 10, 0));
        assertDoesNotThrow(() -> uut.findAuditTrails("NetworkParticipant", "789", 10, 0));
    }

    // ---------------------------------------------------------------------------
    // Pattern edge cases — boundary hex characters in UUID
    // ---------------------------------------------------------------------------

    @Test
    @DisplayName("entityId pattern - UUID with only '0' hex digits - should match")
    void entityIdPattern_uuidAllZeroes_shouldMatch() {
        String allZeroUuid = "00000000-0000-0000-0000-000000000000";
        assertTrue(Pattern.matches(ENTITY_ID_PATTERN, allZeroUuid));
    }

    @Test
    @DisplayName("entityId pattern - UUID with only 'f' hex digits - should match")
    void entityIdPattern_uuidAllF_shouldMatch() {
        String allFUuid = "ffffffff-ffff-ffff-ffff-ffffffffffff";
        assertTrue(Pattern.matches(ENTITY_ID_PATTERN, allFUuid));
    }

    @Test
    @DisplayName("entityId pattern - single digit '1' - should match")
    void entityIdPattern_singleDigitOne_shouldMatch() {
        assertTrue(Pattern.matches(ENTITY_ID_PATTERN, "1"));
    }

    @Test
    @DisplayName("entityId pattern - single digit '0' - should not match")
    void entityIdPattern_singleDigitZero_shouldNotMatch() {
        assertFalse(Pattern.matches(ENTITY_ID_PATTERN, "0"));
    }

    @Test
    @DisplayName("entityId pattern - large positive integer - should match")
    void entityIdPattern_largePositiveInteger_shouldMatch() {
        assertTrue(Pattern.matches(ENTITY_ID_PATTERN, "9999999999999999"));
    }

    // ---------------------------------------------------------------------------
    // Helper
    // ---------------------------------------------------------------------------

    private AuditTrails buildEmptyAuditTrails() {
        return AuditTrails.builder()
                .total(0)
                .batchsize(0)
                .results(Collections.emptyList())
                .build();
    }
}
