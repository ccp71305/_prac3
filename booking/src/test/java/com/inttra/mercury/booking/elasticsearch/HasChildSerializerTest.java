package com.inttra.mercury.booking.elasticsearch;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HasChildSerializerTest {

    @Test
    void testDefaultConstructor() {
        HasChildSerializer serializer = new HasChildSerializer();
        assertNotNull(serializer);
    }

    @Test
    void testConstructorWithClass() {
        HasChildSerializer serializer = new HasChildSerializer(HasChild.class);
        assertNotNull(serializer);
    }

    @Test
    void testSerialize() throws IOException {
        HasChild hasChild = mock(HasChild.class);
        when(hasChild.getType()).thenReturn("childType");
        Bool boolObj = new Bool();
        when(hasChild.getBool()).thenReturn(boolObj);

        JsonGenerator jg = mock(JsonGenerator.class);
        SerializerProvider sp = mock(SerializerProvider.class);

        HasChildSerializer serializer = new HasChildSerializer();
        serializer.serialize(hasChild, jg, sp);

        verify(jg).writeStartObject();
        verify(jg).writeObjectField("type", "childType");
        verify(jg).writeObjectFieldStart("query");
        verify(jg).writeObjectField("bool", boolObj);
        verify(jg, times(2)).writeEndObject();
    }

    @Test
    void testSerialize_NullFields() throws IOException {
        HasChild hasChild = mock(HasChild.class);
        when(hasChild.getType()).thenReturn(null);
        when(hasChild.getBool()).thenReturn(null);

        JsonGenerator jg = mock(JsonGenerator.class);
        SerializerProvider sp = mock(SerializerProvider.class);

        HasChildSerializer serializer = new HasChildSerializer();
        serializer.serialize(hasChild, jg, sp);

        verify(jg).writeStartObject();
        verify(jg).writeObjectField("type", null);
        verify(jg).writeObjectFieldStart("query");
        verify(jg).writeObjectField("bool", null);
        verify(jg, times(2)).writeEndObject();
    }
}