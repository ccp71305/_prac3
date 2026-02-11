package com.inttra.mercury.subscriptions.archive;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonTokenId;
import com.fasterxml.jackson.databind.DeserializationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("LongDateDeserializer - Unit Tests")
class LongDateDeserializerUnitTest {

    @Mock
    private JsonParser jsonParser;

    @Mock
    private DeserializationContext deserializationContext;

    private LongDateDeserializer deserializer;

    @BeforeEach
    void setUp() {
        deserializer = new LongDateDeserializer();
    }

    @Test
    @DisplayName("constructor - no args - should create instance")
    void constructor_noArgs_shouldCreateInstance() {
        // When
        LongDateDeserializer result = assertDoesNotThrow(() -> new LongDateDeserializer());

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("constructor - with Date class - should create instance")
    void constructor_withDateClass_shouldCreateInstance() {
        // When
        LongDateDeserializer result = assertDoesNotThrow(() -> new LongDateDeserializer(Date.class));

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("constructor - with null class - should create instance")
    void constructor_withNullClass_shouldCreateInstance() {
        // When
        LongDateDeserializer result = assertDoesNotThrow(() -> new LongDateDeserializer(null));

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("deserialize - with ID_NUMBER_INT token - should return Date from long")
    void deserialize_withIdNumberIntToken_shouldReturnDateFromLong() throws IOException {
        // Given
        long expectedTimestamp = 1234567890123L;
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_INT);
        when(jsonParser.getText()).thenReturn(String.valueOf(expectedTimestamp));

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNotNull(result);
        assertEquals(expectedTimestamp, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with ID_NUMBER_INT token and zero - should return Date with zero timestamp")
    void deserialize_withIdNumberIntTokenAndZero_shouldReturnDateWithZeroTimestamp() throws IOException {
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
    @DisplayName("deserialize - with ID_NUMBER_INT token and max long value - should return Date")
    void deserialize_withIdNumberIntTokenAndMaxLong_shouldReturnDate() throws IOException {
        // Given
        long maxLong = Long.MAX_VALUE;
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_INT);
        when(jsonParser.getText()).thenReturn(String.valueOf(maxLong));

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNotNull(result);
        assertEquals(maxLong, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with ID_NUMBER_FLOAT token - should return Date from double")
    void deserialize_withIdNumberFloatToken_shouldReturnDateFromDouble() throws IOException {
        // Given
        double timestamp = 1234567890123.456;
        long expectedTimestamp = 1234567890123L;
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_FLOAT);
        when(jsonParser.getText()).thenReturn(String.valueOf(timestamp));

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNotNull(result);
        assertEquals(expectedTimestamp, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with ID_NUMBER_FLOAT token and zero - should return Date with zero timestamp")
    void deserialize_withIdNumberFloatTokenAndZero_shouldReturnDateWithZeroTimestamp() throws IOException {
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
    @DisplayName("deserialize - with ID_NUMBER_FLOAT token and decimal value - should truncate to long")
    void deserialize_withIdNumberFloatTokenAndDecimal_shouldTruncateToLong() throws IOException {
        // Given
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_FLOAT);
        when(jsonParser.getText()).thenReturn("1234567890.999");

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNotNull(result);
        assertEquals(1234567890L, result.getTime());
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
    @DisplayName("deserialize - with negative long value - should return Date with negative timestamp")
    void deserialize_withNegativeLong_shouldReturnDateWithNegativeTimestamp() throws IOException {
        // Given
        long negativeTimestamp = -1234567890123L;
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_INT);
        when(jsonParser.getText()).thenReturn(String.valueOf(negativeTimestamp));

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNotNull(result);
        assertEquals(negativeTimestamp, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with negative double value - should return Date with negative timestamp")
    void deserialize_withNegativeDouble_shouldReturnDateWithNegativeTimestamp() throws IOException {
        // Given
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_FLOAT);
        when(jsonParser.getText()).thenReturn("-1234567890.5");

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNotNull(result);
        assertEquals(-1234567890L, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with very large double - should convert to long correctly")
    void deserialize_withVeryLargeDouble_shouldConvertToLongCorrectly() throws IOException {
        // Given
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_FLOAT);
        when(jsonParser.getText()).thenReturn("9999999999999.99");

        // When
        Date result = deserializer.deserialize(jsonParser, deserializationContext);

        // Then
        assertNotNull(result);
        assertEquals(9999999999999L, result.getTime());
    }
}
