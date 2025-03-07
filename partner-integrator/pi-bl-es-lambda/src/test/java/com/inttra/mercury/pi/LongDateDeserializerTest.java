package com.inttra.mercury.pi;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonTokenId;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.inttra.mercury.pi.lambda.LongDateDeserializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class LongDateDeserializerTest {

    @Test
    void testDeserializeLongDate() throws IOException {
        LongDateDeserializer deserializer = new LongDateDeserializer();
        JsonParser parser = Mockito.mock(JsonParser.class);
        // Mocking getText() to return the string representation of the timestamp
        Mockito.when(parser.getText()).thenReturn("1630948332000");
        // Mocking getCurrentTokenId() to return ID_NUMBER_INT (for integer values)
        Mockito.when(parser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_INT);

        DeserializationContext context = Mockito.mock(DeserializationContext.class);

        Date date = deserializer.deserialize(parser, context);
        assertNotNull(date);
        assertEquals(1630948332000L, date.getTime());
    }


    @Test
    void testDeserializeDateFromFloat() throws IOException {
        LongDateDeserializer deserializer = new LongDateDeserializer();
        JsonParser parser = Mockito.mock(JsonParser.class);
        Mockito.when(parser.getText()).thenReturn("1630948332.000");
        // Mocking getCurrentTokenId() to return ID_NUMBER_FLOAT for floating-point values
        Mockito.when(parser.getCurrentTokenId()).thenReturn(JsonTokenId.ID_NUMBER_FLOAT);
        DeserializationContext context = Mockito.mock(DeserializationContext.class);
        Date date = deserializer.deserialize(parser, context);
        assertNotNull(date);
        assertEquals(1630948332L, date.getTime());
    }

    @Test
    void testDeserializeInvalidValue() throws IOException {
        LongDateDeserializer deserializer = new LongDateDeserializer();
        JsonParser parser = Mockito.mock(JsonParser.class);
        DeserializationContext context = Mockito.mock(DeserializationContext.class);

        Date date = deserializer.deserialize(parser, context);

        assertNull(date);
    }
}