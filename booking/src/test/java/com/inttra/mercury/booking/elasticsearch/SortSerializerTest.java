package com.inttra.mercury.booking.elasticsearch;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class SortSerializerTest {

    @Test
    void testSerialize_WithScriptSortSpec() throws IOException {
        Sort sort = mock(Sort.class);
        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        when(sort.getScriptSortSpec()).thenReturn(new ScriptSortSpec());

        SortSerializer serializer = new SortSerializer();
        serializer.serialize(sort, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeStartObject();
        verify(jsonGenerator).writeObjectField(eq("_script"), any());
        verify(jsonGenerator).writeEndObject();
        verifyNoMoreInteractions(jsonGenerator);
    }

    @Test
    void testSerialize_WithFieldSortSpecs() throws IOException {
        Sort sort = mock(Sort.class);
        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        when(sort.getScriptSortSpec()).thenReturn(null);
        when(sort.getFieldSortSpecs()).thenReturn(List.of(new FieldSortSpec("field1", SortOrder.asc), new FieldSortSpec("field2", SortOrder.desc)));

        SortSerializer serializer = new SortSerializer();
        serializer.serialize(sort, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeObject(any());
        verifyNoMoreInteractions(jsonGenerator);
    }

    @Test
    void testConstructor_Default() {
        SortSerializer serializer = new SortSerializer();
        assertNotNull(serializer);
    }

    @Test
    void testConstructor_WithClass() {
        SortSerializer serializer = new SortSerializer(Sort.class);
        assertNotNull(serializer);
    }
}