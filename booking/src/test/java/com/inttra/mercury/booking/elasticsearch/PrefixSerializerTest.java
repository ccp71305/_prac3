package com.inttra.mercury.booking.elasticsearch;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


public class PrefixSerializerTest {

    @Test
    public void serialize_writesPrefixObjectWithNameAndValue() throws IOException {
        Prefix prefix = new Prefix("testName", "testValue");
        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);
        PrefixSerializer serializer = new PrefixSerializer();

        serializer.serialize(prefix, jsonGenerator, serializerProvider);
        verify(jsonGenerator, times(2)).writeStartObject();
        verify(jsonGenerator).writeFieldName("prefix");
        verify(jsonGenerator).writeObjectField("testName", "testValue");
        verify(jsonGenerator, times(2)).writeEndObject();
    }

    @Test
    public void serialize_handlesNullPrefixGracefully() throws IOException {
        Prefix prefix = new Prefix(null, null);
        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);
        PrefixSerializer serializer = new PrefixSerializer();

        serializer.serialize(prefix, jsonGenerator, serializerProvider);

        verify(jsonGenerator, times(2)).writeStartObject();
        verify(jsonGenerator).writeFieldName("prefix");
        verify(jsonGenerator).writeObjectField(null, null);
        verify(jsonGenerator, times(2)).writeEndObject();
    }

    @Test
    public void serialize_throwsIOExceptionWhenJsonGeneratorFails() throws IOException {
        Prefix prefix = new Prefix("testName", "testValue");
        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);
        PrefixSerializer serializer = new PrefixSerializer();
        doThrow(IOException.class).when(jsonGenerator).writeStartObject();

        assertThrows(IOException.class, () -> serializer.serialize(prefix, jsonGenerator, serializerProvider));
    }
    
}
