
package com.inttra.mercury.shippinginstruction.lambda;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LongDateDeserializerTest {


    @Test
    @DisplayName("Deserialize integer timestamp")
    void testDeserializeInteger() throws IOException {
        JsonParser parser = mock(JsonParser.class);
        DeserializationContext ctxt = mock(DeserializationContext.class);
        // JsonTokenId.ID_NUMBER_INT = 7
        when(parser.getCurrentTokenId()).thenReturn(7); // JsonTokenId.ID_NUMBER_INT
        when(parser.getText()).thenReturn("1700000000000");
        LongDateDeserializer deserializer = new LongDateDeserializer();
        Date date = deserializer.deserialize(parser, ctxt);
        assertNotNull(date);
        assertEquals(1700000000000L, date.getTime());
    }

    @Test
    @DisplayName("Deserialize float timestamp")
    void testDeserializeFloat() throws IOException {
        JsonParser parser = mock(JsonParser.class);
        DeserializationContext ctxt = mock(DeserializationContext.class);
        // JsonTokenId.ID_NUMBER_FLOAT = 8
        when(parser.getCurrentTokenId()).thenReturn(8); // JsonTokenId.ID_NUMBER_FLOAT
        when(parser.getText()).thenReturn("1700000000000.0");
        LongDateDeserializer deserializer = new LongDateDeserializer();
        Date date = deserializer.deserialize(parser, ctxt);
        assertNotNull(date);
        assertEquals(1700000000000L, date.getTime());
    }

    @Test
    @DisplayName("Deserialize unsupported token returns null")
    void testDeserializeUnsupported() throws IOException {
        JsonParser parser = mock(JsonParser.class);
        DeserializationContext ctxt = mock(DeserializationContext.class);
        when(parser.getCurrentTokenId()).thenReturn(1); // Not a number
        LongDateDeserializer deserializer = new LongDateDeserializer();
        Date date = deserializer.deserialize(parser, ctxt);
        assertNull(date);
    }

    @Test
    @DisplayName("Test constructors")
    void testConstructors() {
        assertNotNull(new LongDateDeserializer());
        assertNotNull(new LongDateDeserializer(Date.class));
    }
}
