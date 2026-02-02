package com.inttra.mercury.networkparticipant.persistence.inttra.mapper.oracle;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("InttraCompanyQueryBuilder - Unit Tests")
class InttraCompanyQueryBuilderUnitTest {

    private InttraCompanyQueryBuilder queryBuilder;

    @BeforeEach
    void setUp() {
        queryBuilder = new InttraCompanyQueryBuilder();
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with valid sequence name - should return formatted query")
    void buildSequenceNumberQuery_withValidSequenceName_shouldReturnFormattedQuery() {
        // Given
        String sequenceName = "ES_REQ_FOR_ACCESS_SEQ";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.ES_REQ_FOR_ACCESS_SEQ.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with another sequence name - should return formatted query")
    void buildSequenceNumberQuery_withAnotherSequenceName_shouldReturnFormattedQuery() {
        // Given
        String sequenceName = "ES_REQ_ACCESS_CONTACT_INFO_SEQ";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.ES_REQ_ACCESS_CONTACT_INFO_SEQ.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with geography area sequence - should return formatted query")
    void buildSequenceNumberQuery_withGeographyAreaSequence_shouldReturnFormattedQuery() {
        // Given
        String sequenceName = "ES_GEOGRAPHY_AREA_SEQ";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.ES_GEOGRAPHY_AREA_SEQ.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with simple sequence name - should return formatted query")
    void buildSequenceNumberQuery_withSimpleSequenceName_shouldReturnFormattedQuery() {
        // Given
        String sequenceName = "TEST_SEQ";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.TEST_SEQ.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with lowercase sequence name - should return query with lowercase")
    void buildSequenceNumberQuery_withLowercaseSequenceName_shouldReturnQueryWithLowercase() {
        // Given
        String sequenceName = "test_sequence";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.test_sequence.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with uppercase sequence name - should return query with uppercase")
    void buildSequenceNumberQuery_withUppercaseSequenceName_shouldReturnQueryWithUppercase() {
        // Given
        String sequenceName = "COMPANY_SEQUENCE";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.COMPANY_SEQUENCE.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with mixed case sequence name - should preserve case")
    void buildSequenceNumberQuery_withMixedCaseSequenceName_shouldPreserveCase() {
        // Given
        String sequenceName = "MySequence_Name";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.MySequence_Name.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with sequence name containing numbers - should return formatted query")
    void buildSequenceNumberQuery_withSequenceNameContainingNumbers_shouldReturnFormattedQuery() {
        // Given
        String sequenceName = "SEQ_123_TEST";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.SEQ_123_TEST.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with empty sequence name - should return query with empty name")
    void buildSequenceNumberQuery_withEmptySequenceName_shouldReturnQueryWithEmptyName() {
        // Given
        String sequenceName = "";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA..NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with null sequence name - should return query with null")
    void buildSequenceNumberQuery_withNullSequenceName_shouldReturnQueryWithNull() {
        // Given
        String sequenceName = null;

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.null.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with sequence name containing spaces - should preserve spaces")
    void buildSequenceNumberQuery_withSequenceNameContainingSpaces_shouldPreserveSpaces() {
        // Given
        String sequenceName = "TEST SEQUENCE";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.TEST SEQUENCE.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with sequence name containing special characters - should preserve characters")
    void buildSequenceNumberQuery_withSequenceNameContainingSpecialCharacters_shouldPreserveCharacters() {
        // Given
        String sequenceName = "SEQ@TEST#123";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.SEQ@TEST#123.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - should always contain SELECT keyword")
    void buildSequenceNumberQuery_shouldAlwaysContainSelectKeyword() {
        // Given
        String sequenceName = "ANY_SEQUENCE";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertTrue(result.startsWith("SELECT "));
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - should always contain INTTRA schema")
    void buildSequenceNumberQuery_shouldAlwaysContainInttraSchema() {
        // Given
        String sequenceName = "ANY_SEQUENCE";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertTrue(result.contains("INTTRA."));
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - should always contain NEXTVAL")
    void buildSequenceNumberQuery_shouldAlwaysContainNextval() {
        // Given
        String sequenceName = "ANY_SEQUENCE";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertTrue(result.contains(".NEXTVAL"));
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - should always end with FROM DUAL")
    void buildSequenceNumberQuery_shouldAlwaysEndWithFromDual() {
        // Given
        String sequenceName = "ANY_SEQUENCE";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertTrue(result.endsWith("FROM DUAL"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "ES_REQ_FOR_ACCESS_SEQ",
            "ES_REQ_ACCESS_CONTACT_INFO_SEQ",
            "ES_GEOGRAPHY_AREA_SEQ",
            "COMPANY_SEQ",
            "USER_SEQ",
            "ADDRESS_SEQ",
            "CONTACT_SEQ"
    })
    @DisplayName("buildSequenceNumberQuery - parameterized with multiple sequence names")
    void buildSequenceNumberQuery_parameterizedWithMultipleSequenceNames(String sequenceName) {
        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertTrue(result.startsWith("SELECT INTTRA."));
        assertTrue(result.contains(sequenceName));
        assertTrue(result.contains(".NEXTVAL"));
        assertTrue(result.endsWith("FROM DUAL"));
        assertEquals(String.format("SELECT INTTRA.%s.NEXTVAL FROM DUAL", sequenceName), result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with very long sequence name - should handle correctly")
    void buildSequenceNumberQuery_withVeryLongSequenceName_shouldHandleCorrectly() {
        // Given
        String sequenceName = "VERY_LONG_SEQUENCE_NAME_FOR_TESTING_PURPOSES_ABCDEFGHIJKLMNOPQRSTUVWXYZ";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA." + sequenceName + ".NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with single character sequence name - should handle correctly")
    void buildSequenceNumberQuery_withSingleCharacterSequenceName_shouldHandleCorrectly() {
        // Given
        String sequenceName = "S";

        // When
        String result = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.S.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - called multiple times with same name - should return consistent results")
    void buildSequenceNumberQuery_calledMultipleTimesWithSameName_shouldReturnConsistentResults() {
        // Given
        String sequenceName = "TEST_SEQ";

        // When
        String result1 = queryBuilder.buildSequenceNumberQuery(sequenceName);
        String result2 = queryBuilder.buildSequenceNumberQuery(sequenceName);
        String result3 = queryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertEquals(result1, result2);
        assertEquals(result2, result3);
        assertEquals(result1, result3);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - called with different names - should return different queries")
    void buildSequenceNumberQuery_calledWithDifferentNames_shouldReturnDifferentQueries() {
        // Given
        String sequenceName1 = "SEQ_ONE";
        String sequenceName2 = "SEQ_TWO";

        // When
        String result1 = queryBuilder.buildSequenceNumberQuery(sequenceName1);
        String result2 = queryBuilder.buildSequenceNumberQuery(sequenceName2);

        // Then
        assertNotNull(result1);
        assertNotNull(result2);
        assertTrue(result1.contains(sequenceName1));
        assertTrue(result2.contains(sequenceName2));
        assertTrue(!result1.equals(result2));
    }
}
