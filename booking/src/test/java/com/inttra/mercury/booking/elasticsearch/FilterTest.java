package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class FilterTest {

    @Test
    void testNoArgsConstructor() {
        Filter filter = new Filter();
        assertNull(filter.getGeo_distance());
        assertNull(filter.getTerms());
    }

    @Test
    void testGeoDistanceConstructor() {
        GeoDistance geo = new GeoDistance();
        Filter filter = new Filter(geo);
        assertEquals(geo, filter.getGeo_distance());
        assertNull(filter.getTerms());
    }

    @Test
    void testTermsConstructor() {
        Map<String, List<?>> terms = new HashMap<>();
        terms.put("key", Arrays.asList("a", "b"));
        Filter filter = new Filter(terms);
        assertEquals(terms, filter.getTerms());
        assertNull(filter.getGeo_distance());
    }

    @Test
    void testKeyValuesConstructor() {
        List<String> values = Arrays.asList("x", "y");
        Filter filter = new Filter("testKey", values);
        assertNotNull(filter.getTerms());
        assertEquals(values, filter.getTerms().get("testKey"));
        assertNull(filter.getGeo_distance());
    }

    @Test
    void testSettersAndGetters() {
        Filter filter = new Filter();
        GeoDistance geo = new GeoDistance();
        filter.setGeo_distance(geo);
        assertEquals(geo, filter.getGeo_distance());

        Map<String, List<?>> terms = new HashMap<>();
        terms.put("foo", Collections.singletonList(1));
        filter.setTerms(terms);
        assertEquals(terms, filter.getTerms());
    }

    @Test
    void testSetNullValues() {
        Filter filter = new Filter();
        filter.setGeo_distance(null);
        filter.setTerms(null);
        assertNull(filter.getGeo_distance());
        assertNull(filter.getTerms());
    }
}