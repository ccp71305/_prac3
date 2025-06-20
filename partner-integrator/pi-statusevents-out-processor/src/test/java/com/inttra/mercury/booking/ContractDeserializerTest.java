package com.inttra.mercury.booking;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.inttra.mercury.booking.model.BookingState;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ContractDeserializerTest {

    @Test
    void testDeserializeWithValidStates() throws Exception {
        for (BookingState state : BookingState.values()) {
            String json = "{\"bookingState\":\"" + state.name() + "\"}";
            JsonParser parser = new com.fasterxml.jackson.databind.ObjectMapper().getFactory().createParser(json);
            DeserializationContext ctx = mock(DeserializationContext.class);

            ContractDeserializer deserializer = new ContractDeserializer();
            assertNotNull(deserializer.deserialize(parser, ctx));
        }
    }

    @Test
    void testGetMappedClassWithNullDataNode() throws IOException {
        ContractDeserializer deserializer = new ContractDeserializer();
        String json = "{}";
        JsonParser parser = new com.fasterxml.jackson.databind.ObjectMapper().getFactory().createParser(json);
        DeserializationContext ctx = mock(DeserializationContext.class);
        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            deserializer.deserialize(parser, ctx);
        });
        assertEquals("Missing or Invalid state value.", ex.getMessage());
    }

    @Test
    void testGetMappedClassWithNullStateNode() throws Exception {
        JsonParser parser = mock(JsonParser.class);
        DeserializationContext ctx = mock(DeserializationContext.class);
        JsonNode rootNode = mock(JsonNode.class);

        when(parser.getCodec()).thenReturn(new com.fasterxml.jackson.databind.ObjectMapper());
       // when(parser.getCodec().readTree(parser)).thenReturn(rootNode);
        when(rootNode.findValue("bookingState")).thenReturn(null);

        ContractDeserializer deserializer = new ContractDeserializer();
        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            deserializer.deserialize(parser, ctx);
        });
        assertEquals("Missing or Invalid state value.", ex.getMessage());
    }

    @Test
    void testGetMappedClassWithInvalidState() throws Exception {
        JsonParser parser = mock(JsonParser.class);
        DeserializationContext ctx = mock(DeserializationContext.class);
        JsonNode rootNode = mock(JsonNode.class);
        JsonNode stateNode = mock(JsonNode.class);

        doReturn(new com.fasterxml.jackson.databind.ObjectMapper()).when(parser).getCodec();
       // doReturn(rootNode).when(parser.getCodec()).readTree(any());
        doReturn(stateNode).when(rootNode).findValue(anyString());
        doReturn("INVALID_STATE").when(stateNode).asText();

        ContractDeserializer deserializer = new ContractDeserializer();
        assertThrows(IllegalArgumentException.class, () -> {
            deserializer.deserialize(parser, ctx);
        });
    }
}