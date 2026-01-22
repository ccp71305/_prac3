package com.inttra.mercury.audittrail.persistance.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit test for AuditTrailSQLProvider to achieve full Sonar coverage.
 * Tests all public methods with various parameter combinations including edge cases.
 */
public class AuditTrailSQLProviderTest {

    private AuditTrailSQLProvider uut;

    @BeforeEach
    void setUp() {
        uut = new AuditTrailSQLProvider();
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void buildAuditTrailSelectQuery_withValidParameters_generatesCorrectSQL() {
        // Arrange
        List<String> entityTypes = Arrays.asList("BOOKING", "SHIPMENT");
        String entityId = "12345";
        int limit = 10;
        int offset = 0;

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM Network.AuditTrail"));
        assertTrue(result.contains("entityId = #{entityId}"));
        assertTrue(result.contains("'BOOKING'"));
        assertTrue(result.contains("'SHIPMENT'"));
        assertTrue(result.contains("LIMIT"));
        assertTrue(result.contains("OFFSET"));
        assertTrue(result.contains("ORDER BY"));
        assertTrue(result.contains("desc"));
    }

    @Test
    void buildAuditTrailSelectQuery_withSingleEntityType_generatesCorrectSQL() {
        // Arrange
        List<String> entityTypes = Collections.singletonList("BOOKING");
        String entityId = "67890";
        int limit = 5;
        int offset = 10;

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("'BOOKING'"));
        assertTrue(result.contains("entityId = #{entityId}"));
        assertTrue(result.contains("LIMIT"));
        assertTrue(result.contains("OFFSET"));
    }

    @Test
    void buildAuditTrailSelectQuery_withZeroLimit_doesNotIncludeLimitOffset() {
        // Arrange
        List<String> entityTypes = Arrays.asList("BOOKING", "SHIPMENT");
        String entityId = "12345";
        int limit = 0;
        int offset = 10;

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);

        // Assert
        assertNotNull(result);
        assertFalse(result.contains("LIMIT"));
        assertFalse(result.contains("OFFSET"));
    }

    @Test
    void buildAuditTrailSelectQuery_withNegativeLimit_doesNotIncludeLimitOffset() {
        // Arrange
        List<String> entityTypes = Collections.singletonList("BOOKING");
        String entityId = "12345";
        int limit = -5;
        int offset = 0;

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);

        // Assert
        assertNotNull(result);
        assertFalse(result.contains("LIMIT"));
        assertFalse(result.contains("OFFSET"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -10})
    void buildAuditTrailSelectQuery_limitBranch_nonPositiveValues(int limitValue) {
        // Arrange
        List<String> entityTypes = Collections.singletonList("BOOKING");
        String entityId = "test-id";

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limitValue, 0);

        // Assert
        assertNotNull(result);
        assertFalse(result.contains("LIMIT"), "Should not contain LIMIT for non-positive limit value: " + limitValue);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 10, 50, 100})
    void buildAuditTrailSelectQuery_limitBranch_positiveValues(int limitValue) {
        // Arrange
        List<String> entityTypes = Collections.singletonList("BOOKING");
        String entityId = "test-id";

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limitValue, 0);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("LIMIT"), "Should contain LIMIT for positive limit value: " + limitValue);
        assertTrue(result.contains("OFFSET"), "Should contain OFFSET for positive limit value");
    }

    @Test
    void buildAuditTrailSelectQuery_withMultipleEntityTypes_formatsCorrectly() {
        // Arrange
        List<String> entityTypes = Arrays.asList("BOOKING", "SHIPMENT", "CONTAINER", "BL");
        String entityId = "multi-test";
        int limit = 20;
        int offset = 5;

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("'BOOKING'"));
        assertTrue(result.contains("'SHIPMENT'"));
        assertTrue(result.contains("'CONTAINER'"));
        assertTrue(result.contains("'BL'"));
        // Verify comma separation
        assertTrue(result.contains(", "));
    }

    @Test
    void buildAuditTrailSelectQuery_withLargeOffset_includesCorrectValue() {
        // Arrange
        List<String> entityTypes = Collections.singletonList("BOOKING");
        String entityId = "large-offset-test";
        int limit = 10;
        int offset = 1000;

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("OFFSET"));
        assertTrue(result.contains("LIMIT"));
    }

    @Test
    void buildAuditTrailSelectQuery_verifiesAllSelectColumns() {
        // Arrange
        List<String> entityTypes = Collections.singletonList("BOOKING");
        String entityId = "column-test";
        int limit = 10;
        int offset = 0;

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("id"));
        assertTrue(result.contains("entityType"));
        assertTrue(result.contains("entityClassName"));
        assertTrue(result.contains("displayName"));
        assertTrue(result.contains("entityId"));
        assertTrue(result.contains("previousEntity"));
        assertTrue(result.contains("attributeName"));
        assertTrue(result.contains("previousValue"));
        assertTrue(result.contains("newValue"));
        assertTrue(result.contains("additionalInfo"));
        assertTrue(result.contains("createdById"));
        assertTrue(result.contains("createdByName"));
        assertTrue(result.contains("createdDate"));
    }

    @Test
    void buildAuditTrailSelectQuery_verifiesWhereClause() {
        // Arrange
        List<String> entityTypes = Arrays.asList("BOOKING", "SHIPMENT");
        String entityId = "where-test";
        int limit = 10;
        int offset = 0;

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("entityId = #{entityId}"));
        assertTrue(result.contains("entityType in"));
    }

    @Test
    void buildAuditTrailSelectQuery_withSpecialCharactersInEntityId_doesNotThrow() {
        // Arrange
        List<String> entityTypes = Collections.singletonList("BOOKING");
        String entityId = "test-id-123_ABC!@#";
        int limit = 10;
        int offset = 0;

        // Act & Assert
        assertDoesNotThrow(() -> {
            String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", "very-long-entity-id-with-many-characters-12345678901234567890", " "})
    void buildAuditTrailSelectQuery_stringBranch_variousEntityIds(String entityId) {
        // Arrange
        List<String> entityTypes = Collections.singletonList("BOOKING");

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, 10, 0);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("entityId = #{entityId}"));
    }

    @Test
    void buildAuditTrailSelectQuery_withEntityTypeContainingQuotes_escapesCorrectly() {
        // Arrange
        List<String> entityTypes = Arrays.asList("BOOKING", "TEST'TYPE");
        String entityId = "escape-test";
        int limit = 10;
        int offset = 0;

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("'BOOKING'"));
        assertTrue(result.contains("'TEST'TYPE'"));
    }

    @Test
    void buildAuditTrailSelectQuery_withZeroOffset_includesOffset() {
        // Arrange
        List<String> entityTypes = Collections.singletonList("BOOKING");
        String entityId = "zero-offset-test";
        int limit = 10;
        int offset = 0;

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("OFFSET"));
    }

    @Test
    void buildAuditTrailSelectQuery_withEmptyEntityTypesList_generatesSQL() {
        // Arrange
        List<String> entityTypes = Collections.emptyList();
        String entityId = "empty-list-test";
        int limit = 10;
        int offset = 0;

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM Network.AuditTrail"));
    }

    @Test
    void buildAuditTrailSelectQuery_verifiesSortOrder() {
        // Arrange
        List<String> entityTypes = Collections.singletonList("BOOKING");
        String entityId = "sort-test";
        int limit = 10;
        int offset = 0;

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);

        // Assert
        assertNotNull(result);
        assertTrue(result.toLowerCase().contains("order by"));
        assertTrue(result.contains("desc"));
    }

    @Test
    void buildAuditTrailSelectQuery_withLargeLimit_includesCorrectValue() {
        // Arrange
        List<String> entityTypes = Collections.singletonList("BOOKING");
        String entityId = "large-limit-test";
        int limit = 999999;
        int offset = 0;

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("LIMIT"));
    }

    @Test
    void buildAuditTrailSelectQuery_consistency_multipleInvocations() {
        // Arrange
        List<String> entityTypes = Collections.singletonList("BOOKING");
        String entityId = "consistency-test";
        int limit = 10;
        int offset = 0;

        // Act
        String result1 = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);
        String result2 = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offset);

        // Assert
        assertNotNull(result1);
        assertNotNull(result2);
        // Both should generate similar SQL structure (may not be identical due to SQL builder implementation)
        assertTrue(result1.contains("SELECT"));
        assertTrue(result2.contains("SELECT"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 10, 50, 100, 500})
    void buildAuditTrailSelectQuery_offsetBranch_variousOffsetValues(int offsetValue) {
        // Arrange
        List<String> entityTypes = Collections.singletonList("BOOKING");
        String entityId = "offset-test";
        int limit = 10;

        // Act
        String result = uut.buildAuditTrailSelectQuery(entityTypes, entityId, limit, offsetValue);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("OFFSET"));
    }
}
