package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class MultiMatchTest {

    @Test
    public void testGettersAndSetters() {
        MultiMatch multiMatch = new MultiMatch();

        // Test query
        multiMatch.setQuery("sample query");
        assertEquals("sample query", multiMatch.getQuery());

        // Test fields
        List<String> fields = Arrays.asList("field1", "field2");
        multiMatch.setFields(fields);
        assertEquals(fields, multiMatch.getFields());
    }
}