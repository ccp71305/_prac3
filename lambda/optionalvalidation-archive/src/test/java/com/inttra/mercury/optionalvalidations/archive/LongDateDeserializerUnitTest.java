package com.inttra.mercury.optionalvalidations.archive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonTokenId;
import com.fasterxml.jackson.databind.DeserializationContext;

@ExtendWith(MockitoExtension.class)
@DisplayName("LongDateDeserializer - Unit Tests")
public class LongDateDeserializerUnitTest {

    @Mock
    private JsonParser jsonParser;

    @Mock
    private DeserializationContext deserializationContext;

    private LongDateDeserializer deserializer;

    @BeforeEach
    public void setUp() {
        deserializer = new LongDateDeserializer();
    }

    @Test
    @DisplayName("Constructor - default constructor - should create instance")
    public void constructor_defaultConstructor_shouldCreateInstance() {
        LongDateDeserializer result = new LongDateDeserializer();
        
        assertNotNull(result);
    }

    @Test
    @DisplayName("Constructor - with null parameter - should create instance")
    public void constructor_withNullParameter_shouldCreateInstance() {
        LongDateDeserializer result = new LongDateDeserializer(null);
        
        assertNotNull(result);
    }

    @Test
    @DisplayName("Constructor - with Date class parameter - should create instance")
    public void constructor_withDateClassParameter_shouldCreateInstance() {
        LongDateDeserializer result = new LongDateDeserializer(Date.class);
        
        assertNotNull(result);
    }

    @Test
    @DisplayName("deserialize - with integer token - should return date from long value")
    public void deserialize_withIntegerToken_shouldReturnDateFromLongValue() throws IOException {
        long timestamp = 1234567890000L;
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_INT);
        when(jsonParser.getText()).thenReturn(String.valueOf(timestamp));
        
        Date result = deserializer.deserialize(jsonParser, deserializationContext);
        
        assertNotNull(result);
        assertEquals(timestamp, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with integer token zero - should return date from zero")
    public void deserialize_withIntegerTokenZero_shouldReturnDateFromZero() throws IOException {
        long timestamp = 0L;
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_INT);
        when(jsonParser.getText()).thenReturn(String.valueOf(timestamp));
        
        Date result = deserializer.deserialize(jsonParser, deserializationContext);
        
        assertNotNull(result);
        assertEquals(timestamp, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with integer token negative - should return date from negative value")
    public void deserialize_withIntegerTokenNegative_shouldReturnDateFromNegativeValue() throws IOException {
        long timestamp = -1234567890000L;
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_INT);
        when(jsonParser.getText()).thenReturn(String.valueOf(timestamp));
        
        Date result = deserializer.deserialize(jsonParser, deserializationContext);
        
        assertNotNull(result);
        assertEquals(timestamp, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with float token - should return date from double value")
    public void deserialize_withFloatToken_shouldReturnDateFromDoubleValue() throws IOException {
        double timestamp = 1234567890000.5;
        long expectedTimestamp = (long) timestamp;
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_FLOAT);
        when(jsonParser.getText()).thenReturn(String.valueOf(timestamp));
        
        Date result = deserializer.deserialize(jsonParser, deserializationContext);
        
        assertNotNull(result);
        assertEquals(expectedTimestamp, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with float token zero - should return date from zero")
    public void deserialize_withFloatTokenZero_shouldReturnDateFromZero() throws IOException {
        double timestamp = 0.0;
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_FLOAT);
        when(jsonParser.getText()).thenReturn(String.valueOf(timestamp));
        
        Date result = deserializer.deserialize(jsonParser, deserializationContext);
        
        assertNotNull(result);
        assertEquals(0L, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with float token negative - should return date from negative value")
    public void deserialize_withFloatTokenNegative_shouldReturnDateFromNegativeValue() throws IOException {
        double timestamp = -1234567890000.75;
        long expectedTimestamp = (long) timestamp;
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_FLOAT);
        when(jsonParser.getText()).thenReturn(String.valueOf(timestamp));
        
        Date result = deserializer.deserialize(jsonParser, deserializationContext);
        
        assertNotNull(result);
        assertEquals(expectedTimestamp, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with float token large value - should return date")
    public void deserialize_withFloatTokenLargeValue_shouldReturnDate() throws IOException {
        double timestamp = 9999999999999.9;
        long expectedTimestamp = (long) timestamp;
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_FLOAT);
        when(jsonParser.getText()).thenReturn(String.valueOf(timestamp));
        
        Date result = deserializer.deserialize(jsonParser, deserializationContext);
        
        assertNotNull(result);
        assertEquals(expectedTimestamp, result.getTime());
    }

    @Test
    @DisplayName("deserialize - with string token - should return null")
    public void deserialize_withStringToken_shouldReturnNull() throws IOException {
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_STRING);
        
        Date result = deserializer.deserialize(jsonParser, deserializationContext);
        
        assertNull(result);
    }

    @Test
    @DisplayName("deserialize - with boolean token - should return null")
    public void deserialize_withBooleanToken_shouldReturnNull() throws IOException {
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_TRUE);
        
        Date result = deserializer.deserialize(jsonParser, deserializationContext);
        
        assertNull(result);
    }

    @Test
    @DisplayName("deserialize - with null token - should return null")
    public void deserialize_withNullToken_shouldReturnNull() throws IOException {
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NULL);
        
        Date result = deserializer.deserialize(jsonParser, deserializationContext);
        
        assertNull(result);
    }

    @Test
    @DisplayName("deserialize - with start object token - should return null")
    public void deserialize_withStartObjectToken_shouldReturnNull() throws IOException {
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_START_OBJECT);
        
        Date result = deserializer.deserialize(jsonParser, deserializationContext);
        
        assertNull(result);
    }

    @Test
    @DisplayName("deserialize - with start array token - should return null")
    public void deserialize_withStartArrayToken_shouldReturnNull() throws IOException {
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_START_ARRAY);
        
        Date result = deserializer.deserialize(jsonParser, deserializationContext);
        
        assertNull(result);
    }

    @Test
    @DisplayName("deserialize - with embedded object token - should return null")
    public void deserialize_withEmbeddedObjectToken_shouldReturnNull() throws IOException {
        when(jsonParser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_EMBEDDED_OBJECT);
        
        Date result = deserializer.deserialize(jsonParser, deserializationContext);
        
        assertNull(result);
    }
}
