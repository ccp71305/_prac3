package com.inttra.mercury.auth.lambda;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonTokenId;
import com.fasterxml.jackson.databind.DeserializationContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@DisplayName("LongDateDeserializer - Unit Tests")
class LongDateDeserializerUnitTest {

    @Mock
    private JsonParser jsonParser;

    @Mock
    private DeserializationContext deserializationContext;

    private LongDateDeserializer deserializer;
    
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        deserializer = new LongDateDeserializer();
    }
    
    @AfterEach
    void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
    }

    @Test
    @DisplayName("constructor - default constructor - should create instance")
    void constructor_defaultConstructor_shouldCreateInstance() {
        LongDateDeserializer instance = new LongDateDeserializer();
        assertNotNull(instance);
    }

    @Test
    @DisplayName("constructor - with Date class parameter - should create instance")
    void constructor_withDateClassParameter_shouldCreateInstance() {
        LongDateDeserializer instance = new LongDateDeserializer(Date.class);
        assertNotNull(instance);
    }

    @Test
    @DisplayName("constructor - with null class parameter - should create instance")
    void constructor_withNullClassParameter_shouldCreateInstance() {
        LongDateDeserializer instance = new LongDateDeserializer(null);
        assertNotNull(instance);
    }

    @Test
    @DisplayName("deserialize - with ID_NUMBER_INT token - should return Date from long")
    void deserialize_withIdNumberIntToken_shouldReturnDateFromLong() throws IOException {
        // Given
        long expectedTimestamp = 1609459200000L; // 2021-01-01 00:00:00 UTC
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_INT);
        when(jsonParser.getText()).thenReturn(String.valueOf(expectedTimestamp));

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNotNull(result);
        assertEquals(expectedTimestamp, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with ID_NUMBER_INT token and zero timestamp - should return epoch Date")
    void deserialize_withIdNumberIntTokenAndZeroTimestamp_shouldReturnEpochDate() throws IOException {
        // Given
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_INT);
        when(jsonParser.getText()).thenReturn("0");

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNotNull(result);
        assertEquals(0L, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with ID_NUMBER_INT token and negative timestamp - should return Date")
    void deserialize_withIdNumberIntTokenAndNegativeTimestamp_shouldReturnDate() throws IOException {
        // Given
        long negativeTimestamp = -86400000L; // One day before epoch
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_INT);
        when(jsonParser.getText()).thenReturn(String.valueOf(negativeTimestamp));

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNotNull(result);
        assertEquals(negativeTimestamp, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with ID_NUMBER_FLOAT token - should return Date from double")
    void deserialize_withIdNumberFloatToken_shouldReturnDateFromDouble() throws IOException {
        // Given
        double floatTimestamp = 1609459200000.5; // Float timestamp
        long expectedTimestamp = 1609459200000L;
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_FLOAT);
        when(jsonParser.getText()).thenReturn(String.valueOf(floatTimestamp));

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNotNull(result);
        assertEquals(expectedTimestamp, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with ID_NUMBER_FLOAT token and zero value - should return epoch Date")
    void deserialize_withIdNumberFloatTokenAndZeroValue_shouldReturnEpochDate() throws IOException {
        // Given
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_FLOAT);
        when(jsonParser.getText()).thenReturn("0.0");

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNotNull(result);
        assertEquals(0L, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with ID_NUMBER_FLOAT token and large decimal - should truncate to long")
    void deserialize_withIdNumberFloatTokenAndLargeDecimal_shouldTruncateToLong() throws IOException {
        // Given
        double floatTimestamp = 1609459200999.999; // Float with large decimal
        long expectedTimestamp = 1609459200999L;
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_FLOAT);
        when(jsonParser.getText()).thenReturn(String.valueOf(floatTimestamp));

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNotNull(result);
        assertEquals(expectedTimestamp, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with ID_NUMBER_FLOAT token and negative value - should return Date")
    void deserialize_withIdNumberFloatTokenAndNegativeValue_shouldReturnDate() throws IOException {
        // Given
        double floatTimestamp = -86400000.75;
        long expectedTimestamp = -86400000L;
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_FLOAT);
        when(jsonParser.getText()).thenReturn(String.valueOf(floatTimestamp));

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNotNull(result);
        assertEquals(expectedTimestamp, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with ID_STRING token - should return null")
    void deserialize_withIdStringToken_shouldReturnNull() throws IOException {
        // Given
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_STRING);

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("deserialize - with ID_NULL token - should return null")
    void deserialize_withIdNullToken_shouldReturnNull() throws IOException {
        // Given
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NULL);

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("deserialize - with ID_TRUE token - should return null")
    void deserialize_withIdTrueToken_shouldReturnNull() throws IOException {
        // Given
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_TRUE);

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("deserialize - with ID_FALSE token - should return null")
    void deserialize_withIdFalseToken_shouldReturnNull() throws IOException {
        // Given
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_FALSE);

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("deserialize - with ID_START_ARRAY token - should return null")
    void deserialize_withIdStartArrayToken_shouldReturnNull() throws IOException {
        // Given
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_START_ARRAY);

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("deserialize - with ID_START_OBJECT token - should return null")
    void deserialize_withIdStartObjectToken_shouldReturnNull() throws IOException {
        // Given
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_START_OBJECT);

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("deserialize - with current timestamp - should create correct Date")
    void deserialize_withCurrentTimestamp_shouldCreateCorrectDate() throws IOException {
        // Given
        long currentTimestamp = System.currentTimeMillis();
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_INT);
        when(jsonParser.getText()).thenReturn(String.valueOf(currentTimestamp));

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNotNull(result);
        assertEquals(currentTimestamp, result.getTime());
    }

    @Test
    @DisplayName("deserialize - multiple calls with different token types - should handle correctly")
    void deserialize_multipleCallsWithDifferentTokenTypes_shouldHandleCorrectly() throws IOException {
        // First call with INT
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_INT);
        when(jsonParser.getText()).thenReturn("1000000");
        Date result1 = deserializer.deserialize(jsonParser, deserializationContext);
        assertNotNull(result1);
        assertEquals(1000000L, result1.getTime());

        // Second call with FLOAT
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_FLOAT);
        when(jsonParser.getText()).thenReturn("2000000.5");
        Date result2 = deserializer.deserialize(jsonParser, deserializationContext);
        assertNotNull(result2);
        assertEquals(2000000L, result2.getTime());

        // Third call with STRING (returns null)
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_STRING);
        Date result3 = deserializer.deserialize(jsonParser, deserializationContext);
        assertNull(result3);
    }
}
