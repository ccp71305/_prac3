package com.inttra.mercury.booking.elasticsearch;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SimpleQueryStringSerializerTest {

    @Test
    public void serialize_writesAllFieldsForValidSimpleQueryString() throws IOException {
        SimpleQueryString simpleQueryString = mock(SimpleQueryString.class);
        when(simpleQueryString.getQuery()).thenReturn("test query");
        when(simpleQueryString.getFields()).thenReturn(List.of("field1", "field2"));

        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        new SimpleQueryStringSerializer().serialize(simpleQueryString, jsonGenerator, serializerProvider);

        verify(jsonGenerator, times(2)).writeStartObject();
        verify(jsonGenerator).writeFieldName("simple_query_string");
        verify(jsonGenerator).writeStringField("query", "test query");
        verify(jsonGenerator).writeObjectField("fields", List.of("field1", "field2"));
        verify(jsonGenerator).writeBooleanField("analyze_wildcard", true);
        verify(jsonGenerator, times(2)).writeEndObject();
    }

    @Test
    public void serialize_throwsExceptionWhenSimpleQueryStringIsNull() {
        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        Assertions.assertThatThrownBy(() -> new SimpleQueryStringSerializer().serialize(null, jsonGenerator, serializerProvider))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    public void serialize_writesEmptyFieldsWhenFieldsAreNull() throws IOException {
        SimpleQueryString simpleQueryString = mock(SimpleQueryString.class);
        when(simpleQueryString.getQuery()).thenReturn("test query");
        when(simpleQueryString.getFields()).thenReturn(null);

        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        new SimpleQueryStringSerializer().serialize(simpleQueryString, jsonGenerator, serializerProvider);

        verify(jsonGenerator, times(2)).writeStartObject();
        verify(jsonGenerator).writeFieldName("simple_query_string");
        verify(jsonGenerator).writeStringField("query", "test query");
        verify(jsonGenerator).writeObjectField("fields", null);
        verify(jsonGenerator).writeBooleanField("analyze_wildcard", true);
        verify(jsonGenerator, times(2)).writeEndObject();
    }
}
