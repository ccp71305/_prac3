package com.inttra.mercury.statuseventcode.persistence.mapper.aurora;

import com.inttra.mercury.statuseventcode.model.StatusEventCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("StatusEventCodeSQLBuilder - Unit Tests")
class StatusEventCodeSQLBuilderUnitTest {

    private final StatusEventCodeSQLBuilder builder = new StatusEventCodeSQLBuilder();

    // ========== buildStatusEventCodeSearchQuery Tests ==========

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - with all null fields and active false - should return base query with active WHERE clause")
    void buildStatusEventCodeSearchQuery_withAllNullFieldsAndActiveFalse_shouldReturnBaseQueryWithActiveWhereClause() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .active(false)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM StatusEventCode s"));
        assertTrue(query.contains("s.active = #{active}"));
        assertFalse(query.contains("s.eventCode"));
        assertFalse(query.contains("s.classifier"));
        assertFalse(query.contains("s.description"));
    }

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - with all null fields and active true - should return base query with active WHERE clause")
    void buildStatusEventCodeSearchQuery_withAllNullFieldsAndActiveTrue_shouldReturnBaseQueryWithActiveWhereClause() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .active(true)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("SELECT"));
        assertTrue(query.contains("FROM StatusEventCode s"));
        assertTrue(query.contains("s.active = #{active}"));
    }

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - with eventCode - should include WHERE clause")
    void buildStatusEventCodeSearchQuery_withEventCode_shouldIncludeWhereClause() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .eventCode("EVT001")
                .active(true)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.eventCode = #{eventCode}"));
        assertTrue(query.contains("s.active = #{active}"));
    }

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - with classifier - should include WHERE clause")
    void buildStatusEventCodeSearchQuery_withClassifier_shouldIncludeWhereClause() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .classifier("TYPE_A")
                .active(true)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.classifier = #{classifier}"));
        assertTrue(query.contains("s.active = #{active}"));
    }

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - with description - should include WHERE clause")
    void buildStatusEventCodeSearchQuery_withDescription_shouldIncludeWhereClause() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .description("Test Description")
                .active(true)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.description = #{description}"));
        assertTrue(query.contains("s.active = #{active}"));
    }

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - with all fields - should include all WHERE clauses")
    void buildStatusEventCodeSearchQuery_withAllFields_shouldIncludeAllWhereClauses() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .eventCode("EVT001")
                .classifier("TYPE_A")
                .description("Test Description")
                .active(true)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.eventCode = #{eventCode}"));
        assertTrue(query.contains("s.classifier = #{classifier}"));
        assertTrue(query.contains("s.description = #{description}"));
        assertTrue(query.contains("s.active = #{active}"));
    }

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - should include all SELECT columns")
    void buildStatusEventCodeSearchQuery_shouldIncludeAllSelectColumns() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .active(true)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("`eventCode`"));
        assertTrue(query.contains("`description`"));
        assertTrue(query.contains("`classifier`"));
        assertTrue(query.contains("`active`"));
        assertTrue(query.contains("`createdDateUtc`"));
        assertTrue(query.contains("`createdBy`"));
        assertTrue(query.contains("`lastModifiedDateUtc`"));
        assertTrue(query.contains("`lastModifiedBy`"));
    }

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - with empty string eventCode - should not include WHERE clause")
    void buildStatusEventCodeSearchQuery_withEmptyStringEventCode_shouldNotIncludeWhereClause() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .eventCode("")
                .active(true)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("s.eventCode"));
        assertTrue(query.contains("s.active = #{active}"));
    }

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - with empty string classifier - should not include WHERE clause")
    void buildStatusEventCodeSearchQuery_withEmptyStringClassifier_shouldNotIncludeWhereClause() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .classifier("")
                .active(true)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("s.classifier"));
        assertTrue(query.contains("s.active = #{active}"));
    }

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - with empty string description - should not include WHERE clause")
    void buildStatusEventCodeSearchQuery_withEmptyStringDescription_shouldNotIncludeWhereClause() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .description("")
                .active(true)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("s.description"));
        assertTrue(query.contains("s.active = #{active}"));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("buildStatusEventCodeSearchQuery - parameterized active values - should include active WHERE clause")
    void buildStatusEventCodeSearchQuery_parameterizedActiveValues_shouldIncludeActiveWhereClause(boolean active) {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .active(active)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.active = #{active}"));
    }

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - with eventCode and classifier - should include both WHERE clauses")
    void buildStatusEventCodeSearchQuery_withEventCodeAndClassifier_shouldIncludeBothWhereClauses() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .eventCode("EVT001")
                .classifier("TYPE_A")
                .active(true)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.eventCode = #{eventCode}"));
        assertTrue(query.contains("s.classifier = #{classifier}"));
        assertTrue(query.contains("s.active = #{active}"));
    }

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - with eventCode and description - should include both WHERE clauses")
    void buildStatusEventCodeSearchQuery_withEventCodeAndDescription_shouldIncludeBothWhereClauses() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .eventCode("EVT001")
                .description("Test Description")
                .active(true)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.eventCode = #{eventCode}"));
        assertTrue(query.contains("s.description = #{description}"));
        assertTrue(query.contains("s.active = #{active}"));
    }

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - with classifier and description - should include both WHERE clauses")
    void buildStatusEventCodeSearchQuery_withClassifierAndDescription_shouldIncludeBothWhereClauses() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .classifier("TYPE_A")
                .description("Test Description")
                .active(true)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.classifier = #{classifier}"));
        assertTrue(query.contains("s.description = #{description}"));
        assertTrue(query.contains("s.active = #{active}"));
    }

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - with whitespace eventCode - should include WHERE clause")
    void buildStatusEventCodeSearchQuery_withWhitespaceEventCode_shouldIncludeWhereClause() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .eventCode("   ")
                .active(true)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.eventCode = #{eventCode}"));
        assertTrue(query.contains("s.active = #{active}"));
    }

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - with null eventCode, classifier, and description - should only have active WHERE clause")
    void buildStatusEventCodeSearchQuery_withNullEventCodeClassifierAndDescription_shouldOnlyHaveActiveWhereClause() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .eventCode(null)
                .classifier(null)
                .description(null)
                .active(false)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertFalse(query.contains("s.eventCode"));
        assertFalse(query.contains("s.classifier"));
        assertFalse(query.contains("s.description"));
        assertTrue(query.contains("s.active = #{active}"));
    }

    @Test
    @DisplayName("buildStatusEventCodeSearchQuery - with special characters in description - should include WHERE clause")
    void buildStatusEventCodeSearchQuery_withSpecialCharactersInDescription_shouldIncludeWhereClause() {
        // Given
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .description("Test & Special <chars>")
                .active(true)
                .build();

        // When
        String query = builder.buildStatusEventCodeSearchQuery(statusEventCode);

        // Then
        assertNotNull(query);
        assertTrue(query.contains("s.description = #{description}"));
        assertTrue(query.contains("s.active = #{active}"));
    }
}
