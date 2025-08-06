package com.inttra.mercury.booking.resources;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SearchResponseSerializerTest {

    @Test
    public void serialize_writesAllFieldsWhenAllValuesArePresent() throws IOException {
        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getTotal()).thenReturn(100L);
        when(searchResponse.getSize()).thenReturn(10L);
        when(searchResponse.getFrom()).thenReturn(0L);
        SearchResultSummary summary = mock(SearchResultSummary.class);
        when(searchResponse.getSummary()).thenReturn(summary);
        when(searchResponse.getResults()).thenReturn("[{\"id\":1}]");

        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        new SearchResponseSerializer().serialize(searchResponse, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeStartObject();
        verify(jsonGenerator).writeNumberField("total", 100L);
        verify(jsonGenerator).writeNumberField("size", 10L);
        verify(jsonGenerator).writeNumberField("from", 0L);
        verify(jsonGenerator).writeObjectField("summary", summary);
        verify(jsonGenerator).writeFieldName("results");
        verify(jsonGenerator).writeStartArray();
        verify(jsonGenerator).writeRaw("[{\"id\":1}]");
        verify(jsonGenerator).writeEndArray();
        verify(jsonGenerator).writeEndObject();
    }

    @Test
    public void serialize_skipsSummaryWhenSummaryIsNull() throws IOException {
        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getTotal()).thenReturn(100L);
        when(searchResponse.getSize()).thenReturn(10L);
        when(searchResponse.getFrom()).thenReturn(0L);
        when(searchResponse.getSummary()).thenReturn(null);
        when(searchResponse.getResults()).thenReturn("[{\"id\":1}]");

        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        new SearchResponseSerializer().serialize(searchResponse, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeStartObject();
        verify(jsonGenerator).writeNumberField("total", 100L);
        verify(jsonGenerator).writeNumberField("size", 10L);
        verify(jsonGenerator).writeNumberField("from", 0L);
        verify(jsonGenerator, never()).writeObjectField(eq("summary"), any());
        verify(jsonGenerator).writeFieldName("results");
        verify(jsonGenerator).writeStartArray();
        verify(jsonGenerator).writeRaw("[{\"id\":1}]");
        verify(jsonGenerator).writeEndArray();
        verify(jsonGenerator).writeEndObject();
    }

    @Test
    public void serialize_writesEmptyArrayWhenResultsAreNull() throws IOException {
        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getTotal()).thenReturn(100L);
        when(searchResponse.getSize()).thenReturn(10L);
        when(searchResponse.getFrom()).thenReturn(0L);
        SearchResultSummary summary = mock(SearchResultSummary.class);
        when(searchResponse.getSummary()).thenReturn(summary);
        when(searchResponse.getResults()).thenReturn(null);

        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        new SearchResponseSerializer().serialize(searchResponse, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeStartObject();
        verify(jsonGenerator).writeNumberField("total", 100L);
        verify(jsonGenerator).writeNumberField("size", 10L);
        verify(jsonGenerator).writeNumberField("from", 0L);
        verify(jsonGenerator).writeObjectField("summary", summary);
        verify(jsonGenerator).writeFieldName("results");
        verify(jsonGenerator).writeStartArray();
        verify(jsonGenerator, never()).writeRaw(anyString());
        verify(jsonGenerator).writeEndArray();
        verify(jsonGenerator).writeEndObject();
    }
}
