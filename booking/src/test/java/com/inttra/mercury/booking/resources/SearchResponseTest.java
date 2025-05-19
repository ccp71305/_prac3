package com.inttra.mercury.booking.resources;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.inttra.mercury.booking.elasticsearch.IndexedBooking;
import io.swagger.converter.ModelConverterContext;
import io.swagger.models.Model;
import io.swagger.models.ModelImpl;
import io.swagger.models.properties.ObjectProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.annotation.Annotation;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SearchResponseTest {

    @Test
    public void serialize_writesDefaultValuesWhenFieldsAreNotSet() throws IOException {
        SearchResponse searchResponse = new SearchResponse();

        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        new SearchResponseSerializer().serialize(searchResponse, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeStartObject();
        verify(jsonGenerator).writeNumberField("total", 0L);
        verify(jsonGenerator).writeNumberField("size", 1000L);
        verify(jsonGenerator).writeNumberField("from", 0L);
        verify(jsonGenerator, never()).writeObjectField(eq("summary"), any());
        verify(jsonGenerator).writeFieldName("results");
        verify(jsonGenerator).writeStartArray();
        verify(jsonGenerator, never()).writeRaw(anyString());
        verify(jsonGenerator).writeEndArray();
        verify(jsonGenerator).writeEndObject();
    }

    @Test
    public void serialize_handlesNullFieldsGracefully() throws IOException {
        SearchResponse searchResponse = new SearchResponse(0, 0, 0, null, null);

        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        new SearchResponseSerializer().serialize(searchResponse, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeStartObject();
        verify(jsonGenerator).writeNumberField("total", 0L);
        verify(jsonGenerator).writeNumberField("size", 0L);
        verify(jsonGenerator).writeNumberField("from", 0L);
        verify(jsonGenerator, never()).writeObjectField(eq("summary"), any());
        verify(jsonGenerator).writeFieldName("results");
        verify(jsonGenerator).writeStartArray();
        verify(jsonGenerator, never()).writeRaw(anyString());
        verify(jsonGenerator).writeEndArray();
        verify(jsonGenerator).writeEndObject();
    }

    //@Test
    public void getModelIncludesAllExpectedProperties() {
        ModelConverterContext context = mock(ModelConverterContext.class);
        when(context.resolve(SearchResultSummary.class)).thenReturn(new ModelImpl());
        when(context.resolveProperty(eq(IndexedBooking.class), any(Annotation[].class))).thenReturn(new ObjectProperty());

        Model model = SearchResponse.getModel(context);

        Assertions.assertNotNull(model.getProperties().get("from"));
        Assertions.assertNotNull(model.getProperties().get("size"));
        Assertions.assertNotNull(model.getProperties().get("total"));
        Assertions.assertNotNull(model.getProperties().get("summary"));
        Assertions.assertNotNull(model.getProperties().get("results"));
    }

   // @Test
    public void getModelSetsCorrectDescriptionsForProperties() {
        ModelConverterContext context = mock(ModelConverterContext.class);
        when(context.resolve(any())).thenReturn(new ModelImpl());
        when(context.resolveProperty(eq(IndexedBooking.class), any(Annotation[].class))).thenReturn(new ObjectProperty());

        Model model = SearchResponse.getModel(context);

        Assertions.assertEquals("Results start at this (zero-based) offset", model.getProperties().get("from").getDescription());
        Assertions.assertEquals("Number of results returned", model.getProperties().get("size").getDescription());
        Assertions.assertEquals("Total number of results found", model.getProperties().get("total").getDescription());
        Assertions.assertEquals("Summary of results", model.getProperties().get("summary").getDescription());
        Assertions.assertEquals("Search results", model.getProperties().get("results").getDescription());
    }
}
