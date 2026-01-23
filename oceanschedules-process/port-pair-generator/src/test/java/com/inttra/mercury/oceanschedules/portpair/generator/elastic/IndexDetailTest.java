package com.inttra.mercury.oceanschedules.portpair.generator.elastic;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link IndexDetail}.
 * Tests the data model class used for Elasticsearch index details.
 */
class IndexDetailTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testDefaultConstructor() {
        IndexDetail indexDetail = new IndexDetail();
        assertNotNull(indexDetail, "IndexDetail should be instantiated");
    }

    @Test
    void testSettersAndGetters() {
        IndexDetail indexDetail = new IndexDetail();
        
        indexDetail.setHealth("green");
        indexDetail.setStatus("open");
        indexDetail.setIndex("os-pre-fetch-maersk-2026-01-22");
        indexDetail.setUuid("test-uuid-12345");
        indexDetail.setPri("1");
        indexDetail.setRep("1");
        indexDetail.setDocsCount("1000");
        indexDetail.setDocsDeleted("10");
        indexDetail.setStoreSize("10mb");
        indexDetail.setPriStoreSize("5mb");
        
        Date now = new Date();
        indexDetail.setCreationDate(now);

        assertEquals("green", indexDetail.getHealth());
        assertEquals("open", indexDetail.getStatus());
        assertEquals("os-pre-fetch-maersk-2026-01-22", indexDetail.getIndex());
        assertEquals("test-uuid-12345", indexDetail.getUuid());
        assertEquals("1", indexDetail.getPri());
        assertEquals("1", indexDetail.getRep());
        assertEquals("1000", indexDetail.getDocsCount());
        assertEquals("10", indexDetail.getDocsDeleted());
        assertEquals("10mb", indexDetail.getStoreSize());
        assertEquals("5mb", indexDetail.getPriStoreSize());
        assertEquals(now, indexDetail.getCreationDate());
    }

    @Test
    void testEqualsAndHashCode() {
        IndexDetail indexDetail1 = new IndexDetail();
        indexDetail1.setHealth("green");
        indexDetail1.setStatus("open");
        indexDetail1.setIndex("test-index");
        indexDetail1.setUuid("uuid-1");

        IndexDetail indexDetail2 = new IndexDetail();
        indexDetail2.setHealth("green");
        indexDetail2.setStatus("open");
        indexDetail2.setIndex("test-index");
        indexDetail2.setUuid("uuid-1");

        IndexDetail indexDetail3 = new IndexDetail();
        indexDetail3.setHealth("yellow");
        indexDetail3.setStatus("open");
        indexDetail3.setIndex("test-index");
        indexDetail3.setUuid("uuid-2");

        assertEquals(indexDetail1, indexDetail2, "Equal objects should be equal");
        assertNotEquals(indexDetail1, indexDetail3, "Different objects should not be equal");
        assertEquals(indexDetail1.hashCode(), indexDetail2.hashCode(), "Equal objects should have same hash code");
    }

    @Test
    void testToString() {
        IndexDetail indexDetail = new IndexDetail();
        indexDetail.setHealth("green");
        indexDetail.setIndex("test-index");
        
        String toString = indexDetail.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("IndexDetail"), "toString should contain class name");
        assertTrue(toString.contains("green"), "toString should contain health value");
        assertTrue(toString.contains("test-index"), "toString should contain index value");
    }

    @Test
    void testJsonPropertyAnnotations() throws Exception {
        String json = "{" +
                "\"health\":\"green\"," +
                "\"status\":\"open\"," +
                "\"index\":\"os-pre-fetch-test-2026-01-22\"," +
                "\"uuid\":\"test-uuid\"," +
                "\"pri\":\"1\"," +
                "\"rep\":\"1\"," +
                "\"docs.count\":\"500\"," +
                "\"docs.deleted\":\"5\"," +
                "\"store.size\":\"5mb\"," +
                "\"pri.store.size\":\"2.5mb\"," +
                "\"creation.date.string\":\"2026-01-22T10:30:00.000Z\"" +
                "}";

        IndexDetail indexDetail = objectMapper.readValue(json, IndexDetail.class);

        assertEquals("green", indexDetail.getHealth());
        assertEquals("open", indexDetail.getStatus());
        assertEquals("os-pre-fetch-test-2026-01-22", indexDetail.getIndex());
        assertEquals("test-uuid", indexDetail.getUuid());
        assertEquals("1", indexDetail.getPri());
        assertEquals("1", indexDetail.getRep());
        assertEquals("500", indexDetail.getDocsCount());
        assertEquals("5", indexDetail.getDocsDeleted());
        assertEquals("5mb", indexDetail.getStoreSize());
        assertEquals("2.5mb", indexDetail.getPriStoreSize());
        assertNotNull(indexDetail.getCreationDate());
    }

    @Test
    void testJsonSerialization() throws Exception {
        IndexDetail indexDetail = new IndexDetail();
        indexDetail.setHealth("yellow");
        indexDetail.setStatus("open");
        indexDetail.setIndex("os-pre-fetch-msc-2026-01-22");
        indexDetail.setUuid("uuid-abc-123");
        indexDetail.setPri("2");
        indexDetail.setRep("2");
        indexDetail.setDocsCount("2000");
        indexDetail.setDocsDeleted("20");
        indexDetail.setStoreSize("20mb");
        indexDetail.setPriStoreSize("10mb");
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        Date testDate = sdf.parse("2026-01-22T12:00:00.000Z");
        indexDetail.setCreationDate(testDate);

        String json = objectMapper.writeValueAsString(indexDetail);
        assertNotNull(json);
        assertTrue(json.contains("yellow"));
        assertTrue(json.contains("os-pre-fetch-msc-2026-01-22"));
        assertTrue(json.contains("\"docs.count\":\"2000\""));
        assertTrue(json.contains("\"docs.deleted\":\"20\""));
        assertTrue(json.contains("\"store.size\":\"20mb\""));
        assertTrue(json.contains("\"pri.store.size\":\"10mb\""));
    }

    @Test
    void testNullValues() {
        IndexDetail indexDetail = new IndexDetail();
        
        assertNull(indexDetail.getHealth());
        assertNull(indexDetail.getStatus());
        assertNull(indexDetail.getIndex());
        assertNull(indexDetail.getUuid());
        assertNull(indexDetail.getPri());
        assertNull(indexDetail.getRep());
        assertNull(indexDetail.getDocsCount());
        assertNull(indexDetail.getDocsDeleted());
        assertNull(indexDetail.getStoreSize());
        assertNull(indexDetail.getPriStoreSize());
        assertNull(indexDetail.getCreationDate());
    }

    @Test
    void testPartialJsonDeserialization() throws Exception {
        String json = "{\"health\":\"green\",\"index\":\"test-index\"}";
        
        IndexDetail indexDetail = objectMapper.readValue(json, IndexDetail.class);
        
        assertEquals("green", indexDetail.getHealth());
        assertEquals("test-index", indexDetail.getIndex());
        assertNull(indexDetail.getStatus());
        assertNull(indexDetail.getDocsCount());
    }

    @Test
    void testHealthStatuses() {
        IndexDetail greenIndex = new IndexDetail();
        greenIndex.setHealth("green");
        assertEquals("green", greenIndex.getHealth());

        IndexDetail yellowIndex = new IndexDetail();
        yellowIndex.setHealth("yellow");
        assertEquals("yellow", yellowIndex.getHealth());

        IndexDetail redIndex = new IndexDetail();
        redIndex.setHealth("red");
        assertEquals("red", redIndex.getHealth());
    }

    @Test
    void testIndexStatuses() {
        IndexDetail openIndex = new IndexDetail();
        openIndex.setStatus("open");
        assertEquals("open", openIndex.getStatus());

        IndexDetail closedIndex = new IndexDetail();
        closedIndex.setStatus("close");
        assertEquals("close", closedIndex.getStatus());
    }
}
