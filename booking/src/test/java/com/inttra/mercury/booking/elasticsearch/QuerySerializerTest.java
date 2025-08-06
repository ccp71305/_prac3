package com.inttra.mercury.booking.elasticsearch;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class QuerySerializerTest {

    private QuerySerializer serializer;
    private JsonGenerator jg;
    private SerializerProvider sp;

    @BeforeEach
    void setUp() {
        serializer = new QuerySerializer();
        jg = mock(JsonGenerator.class);
        sp = mock(SerializerProvider.class);
    }

    @Test
    void testSerialize_AllFieldsNull() throws IOException {
        Query query = mock(Query.class);
        when(query.getFrom()).thenReturn(0l);
        when(query.getSize()).thenReturn(10l);

        serializer.serialize(query, jg, sp);

        verify(jg,atLeastOnce()).writeStartObject();
        verify(jg).writeBooleanField("_source", true);
        verify(jg).writeNumberField("from", 0l);
        verify(jg).writeNumberField("size", 10l);
        verify(jg).writeFieldName("query");
        verify(jg, atLeastOnce()).writeStartObject();
        verify(jg, atLeastOnce()).writeEndObject();
    }

    @Test
    void testSerialize_WithScriptFields() throws IOException {
        Query query = mock(Query.class);
        Map<String, Script> scriptFields = new HashMap<>();
        scriptFields.put("field1", mock(Script.class));
        when(query.getFrom()).thenReturn(1l);
        when(query.getSize()).thenReturn(2l);
        when(query.getScriptFields()).thenReturn(scriptFields);

        serializer.serialize(query, jg, sp);

        verify(jg).writeFieldName("script_fields");
        verify(jg, times(4)).writeStartObject();
        verify(jg).writeFieldName("field1");
        verify(jg).writeObjectField(eq("script"), any(Script.class));
        verify(jg, times(3)).writeEndObject();
    }

    @Test
    void testSerialize_WithSort() throws IOException {
        Query query = mock(Query.class);
        Sort sort = new Sort();
        when(query.getFrom()).thenReturn(1l);
        when(query.getSize()).thenReturn(2l);
        when(query.getSort()).thenReturn(sort);

        serializer.serialize(query, jg, sp);

        verify(jg).writeObjectField("sort", sort);
    }

    @Test
    void testSerialize_WithAggs() throws IOException {
        Query query = mock(Query.class);
        Aggregation agg = mock(Aggregation.class);
        when(agg.getAggregationType()).thenReturn("terms");
        Map<String, Aggregation> aggs = new HashMap<>();
        aggs.put("agg1", agg);
        when(query.getFrom()).thenReturn(1l);
        when(query.getSize()).thenReturn(2l);
        when(query.getAggs()).thenReturn(aggs);

        serializer.serialize(query, jg, sp);

        verify(jg).writeFieldName("aggs");
        verify(jg, times(4)).writeStartObject();
        verify(jg).writeFieldName("agg1");
        verify(jg).writeObjectField("terms", agg);
        verify(jg, times(3)).writeEndObject();
    }

    @Test
    void testSerialize_WithAllQueryFields() throws IOException {
        Query query = mock(Query.class);
        Bool bool = new Bool();
        MultiMatch multiMatch = new MultiMatch();
        Nested nested = new Nested();
         HasChild hasChild = new HasChild();
        SimpleQueryString simpleQueryString = new SimpleQueryString();
        when(query.getFrom()).thenReturn(1l);
        when(query.getSize()).thenReturn(2l);
        when(query.getBool()).thenReturn(bool);
        when(query.getMultiMatch()).thenReturn(multiMatch);
        when(query.getNested()).thenReturn(nested);
        when(query.getHasChild()).thenReturn(hasChild);
        when(query.getSimpleQueryString()).thenReturn(simpleQueryString);

        serializer.serialize(query, jg, sp);

        verify(jg).writeObjectField("bool", bool);
        verify(jg).writeObjectField("multi_match", multiMatch);
        verify(jg).writeObjectField("nested", nested);
        verify(jg).writeObjectField("has_child", hasChild);
        // Note: The code writes simple_query_string with getHasChild(), which may be a bug.
        verify(jg).writeObjectField("simple_query_string", hasChild);
    }
}