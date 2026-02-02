package com.inttra.mercury.user.persistence.inttra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("SequenceQueryBuilder - Unit Tests")
class SequenceQueryBuilderUnitTest {

    private SequenceQueryBuilder sequenceQueryBuilder;

    private static final String TEST_SEQUENCE_NAME = "es_user_seq";
    private static final String EXPECTED_QUERY_FORMAT = "SELECT INTTRA.%s.NEXTVAL FROM DUAL";

    @BeforeEach
    void setUp() {
        sequenceQueryBuilder = new SequenceQueryBuilder();
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with valid sequence name - should return correct query")
    void buildSequenceNumberQuery_withValidSequenceName_shouldReturnCorrectQuery() {
        // Given
        String sequenceName = TEST_SEQUENCE_NAME;
        String expectedQuery = String.format(EXPECTED_QUERY_FORMAT, sequenceName);

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals(expectedQuery, result);
        assertEquals("SELECT INTTRA.es_user_seq.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with es_data_security_seq - should return correct query")
    void buildSequenceNumberQuery_withDataSecuritySeq_shouldReturnCorrectQuery() {
        // Given
        String sequenceName = "es_data_security_seq";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.es_data_security_seq.NEXTVAL FROM DUAL", result);
        assertTrue(result.contains("INTTRA."));
        assertTrue(result.contains(".NEXTVAL"));
        assertTrue(result.contains("FROM DUAL"));
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with es_contact_seq - should return correct query")
    void buildSequenceNumberQuery_withContactSeq_shouldReturnCorrectQuery() {
        // Given
        String sequenceName = "es_contact_seq";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.es_contact_seq.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with es_user_seq - should return correct query")
    void buildSequenceNumberQuery_withUserSeq_shouldReturnCorrectQuery() {
        // Given
        String sequenceName = "es_user_seq";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.es_user_seq.NEXTVAL FROM DUAL", result);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "es_user_seq",
            "es_contact_seq",
            "es_data_security_seq",
            "test_sequence",
            "SEQUENCE_NAME",
            "seq123",
            "my_seq_name"
    })
    @DisplayName("buildSequenceNumberQuery - with various valid sequence names - should not throw")
    void buildSequenceNumberQuery_withVariousValidSequenceNames_shouldNotThrow(String sequenceName) {
        // When
        String result = assertDoesNotThrow(() -> sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName));

        // Then
        assertNotNull(result);
        assertTrue(result.startsWith("SELECT INTTRA."));
        assertTrue(result.contains(sequenceName));
        assertTrue(result.endsWith(".NEXTVAL FROM DUAL"));
    }

    @ParameterizedTest
    @CsvSource({
            "es_user_seq, SELECT INTTRA.es_user_seq.NEXTVAL FROM DUAL",
            "es_contact_seq, SELECT INTTRA.es_contact_seq.NEXTVAL FROM DUAL",
            "es_data_security_seq, SELECT INTTRA.es_data_security_seq.NEXTVAL FROM DUAL",
            "test_seq, SELECT INTTRA.test_seq.NEXTVAL FROM DUAL",
            "MY_SEQ, SELECT INTTRA.MY_SEQ.NEXTVAL FROM DUAL"
    })
    @DisplayName("buildSequenceNumberQuery - CSV test with expected outputs - should match expected query")
    void buildSequenceNumberQuery_csvTestWithExpectedOutputs_shouldMatchExpectedQuery(String sequenceName, String expectedQuery) {
        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertEquals(expectedQuery, result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - query format verification - should contain all required parts")
    void buildSequenceNumberQuery_queryFormatVerification_shouldContainAllRequiredParts() {
        // Given
        String sequenceName = "test_sequence";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertTrue(result.contains("SELECT"), "Query should start with SELECT");
        assertTrue(result.contains("INTTRA."), "Query should contain INTTRA schema");
        assertTrue(result.contains(sequenceName), "Query should contain the sequence name");
        assertTrue(result.contains(".NEXTVAL"), "Query should contain .NEXTVAL");
        assertTrue(result.contains("FROM DUAL"), "Query should contain FROM DUAL");
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with uppercase sequence name - should return query as is")
    void buildSequenceNumberQuery_withUppercaseSequenceName_shouldReturnQueryAsIs() {
        // Given
        String sequenceName = "ES_USER_SEQ";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.ES_USER_SEQ.NEXTVAL FROM DUAL", result);
        assertTrue(result.contains("ES_USER_SEQ"));
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with lowercase sequence name - should return query as is")
    void buildSequenceNumberQuery_withLowercaseSequenceName_shouldReturnQueryAsIs() {
        // Given
        String sequenceName = "es_user_seq";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.es_user_seq.NEXTVAL FROM DUAL", result);
        assertTrue(result.contains("es_user_seq"));
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with mixed case sequence name - should return query as is")
    void buildSequenceNumberQuery_withMixedCaseSequenceName_shouldReturnQueryAsIs() {
        // Given
        String sequenceName = "Es_User_Seq";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.Es_User_Seq.NEXTVAL FROM DUAL", result);
        assertTrue(result.contains("Es_User_Seq"));
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with numeric sequence name - should return correct query")
    void buildSequenceNumberQuery_withNumericSequenceName_shouldReturnCorrectQuery() {
        // Given
        String sequenceName = "seq123";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.seq123.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with sequence name containing underscores - should return correct query")
    void buildSequenceNumberQuery_withSequenceNameContainingUnderscores_shouldReturnCorrectQuery() {
        // Given
        String sequenceName = "my_test_sequence_name";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.my_test_sequence_name.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with single character sequence name - should return correct query")
    void buildSequenceNumberQuery_withSingleCharacterSequenceName_shouldReturnCorrectQuery() {
        // Given
        String sequenceName = "s";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.s.NEXTVAL FROM DUAL", result);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "  ", "\t", "\n"})
    @DisplayName("buildSequenceNumberQuery - with null, empty or whitespace sequence name - should not throw")
    void buildSequenceNumberQuery_withNullEmptyOrWhitespaceSequenceName_shouldNotThrow(String sequenceName) {
        // When & Then
        assertDoesNotThrow(() -> sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName));
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with null sequence name - should return query with null")
    void buildSequenceNumberQuery_withNullSequenceName_shouldReturnQueryWithNull() {
        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(null);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.null.NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with empty sequence name - should return query with empty")
    void buildSequenceNumberQuery_withEmptySequenceName_shouldReturnQueryWithEmpty() {
        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery("");

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA..NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with whitespace sequence name - should return query with whitespace")
    void buildSequenceNumberQuery_withWhitespaceSequenceName_shouldReturnQueryWithWhitespace() {
        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(" ");

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA. .NEXTVAL FROM DUAL", result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - called multiple times - should return consistent results")
    void buildSequenceNumberQuery_calledMultipleTimes_shouldReturnConsistentResults() {
        // Given
        String sequenceName = "test_seq";

        // When
        String result1 = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);
        String result2 = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);
        String result3 = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertEquals(result1, result2);
        assertEquals(result2, result3);
        assertEquals(result1, result3);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with special characters in sequence name - should return query as is")
    void buildSequenceNumberQuery_withSpecialCharactersInSequenceName_shouldReturnQueryAsIs() {
        // Given
        String sequenceName = "seq$name#123";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertEquals("SELECT INTTRA.seq$name#123.NEXTVAL FROM DUAL", result);
        assertTrue(result.contains("seq$name#123"));
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - with long sequence name - should return correct query")
    void buildSequenceNumberQuery_withLongSequenceName_shouldReturnCorrectQuery() {
        // Given
        String sequenceName = "very_long_sequence_name_for_testing_purposes_with_many_characters";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertNotNull(result);
        assertTrue(result.contains(sequenceName));
        assertEquals(String.format("SELECT INTTRA.%s.NEXTVAL FROM DUAL", sequenceName), result);
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - string format verification - should use correct format")
    void buildSequenceNumberQuery_stringFormatVerification_shouldUseCorrectFormat() {
        // Given
        String sequenceName = "test_seq";
        String expectedFormat = "SELECT INTTRA.test_seq.NEXTVAL FROM DUAL";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertEquals(expectedFormat, result);
        assertEquals(expectedFormat.length(), result.length());
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - schema name verification - should always use INTTRA schema")
    void buildSequenceNumberQuery_schemaNameVerification_shouldAlwaysUseInttraSchema() {
        // Given
        String sequenceName = "any_sequence";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertTrue(result.contains("INTTRA."));
        assertTrue(result.startsWith("SELECT INTTRA."));
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - nextval verification - should always use NEXTVAL")
    void buildSequenceNumberQuery_nextvalVerification_shouldAlwaysUseNextval() {
        // Given
        String sequenceName = "any_sequence";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertTrue(result.contains(".NEXTVAL"));
    }

    @Test
    @DisplayName("buildSequenceNumberQuery - from dual verification - should always use FROM DUAL")
    void buildSequenceNumberQuery_fromDualVerification_shouldAlwaysUseFromDual() {
        // Given
        String sequenceName = "any_sequence";

        // When
        String result = sequenceQueryBuilder.buildSequenceNumberQuery(sequenceName);

        // Then
        assertTrue(result.endsWith("FROM DUAL"));
        assertTrue(result.contains("FROM DUAL"));
    }

    @Test
    @DisplayName("constructor - should create instance successfully")
    void constructor_shouldCreateInstanceSuccessfully() {
        // When
        SequenceQueryBuilder instance = assertDoesNotThrow(() -> new SequenceQueryBuilder());

        // Then
        assertNotNull(instance);
    }

    @Test
    @DisplayName("multiple instances - should work independently")
    void multipleInstances_shouldWorkIndependently() {
        // Given
        SequenceQueryBuilder instance1 = new SequenceQueryBuilder();
        SequenceQueryBuilder instance2 = new SequenceQueryBuilder();

        // When
        String result1 = instance1.buildSequenceNumberQuery("seq1");
        String result2 = instance2.buildSequenceNumberQuery("seq2");

        // Then
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals("SELECT INTTRA.seq1.NEXTVAL FROM DUAL", result1);
        assertEquals("SELECT INTTRA.seq2.NEXTVAL FROM DUAL", result2);
    }
}
