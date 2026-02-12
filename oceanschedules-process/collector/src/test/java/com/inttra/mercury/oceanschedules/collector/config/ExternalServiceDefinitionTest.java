package com.inttra.mercury.oceanschedules.collector.config;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ExternalServiceDefinitionTest {

    @Test
    void testDefaultConstructor() {
        // Act
        ExternalServiceDefinition definition = new ExternalServiceDefinition();

        // Assert
        assertNotNull(definition);
        assertEquals(2, definition.getRetry()); // default value
    }

    @Test
    void testGettersAndSetters() {
        // Arrange
        ExternalServiceDefinition definition = new ExternalServiceDefinition();
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer token");
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("limit", "100");
        List<String> scacs = Arrays.asList("MAEU", "MSCU");

        // Act
        definition.setName("maersk-api");
        definition.setUri("https://api.maersk.com/schedules");
        definition.setMethod("GET");
        definition.setHeaders(headers);
        definition.setQueryParams(queryParams);
        definition.setRetry(5);
        definition.setScacs(scacs);
        definition.setJobIntervalMinutes(30);

        // Assert
        assertEquals("maersk-api", definition.getName());
        assertEquals("https://api.maersk.com/schedules", definition.getUri());
        assertEquals("GET", definition.getMethod());
        assertEquals(headers, definition.getHeaders());
        assertEquals(queryParams, definition.getQueryParams());
        assertEquals(5, definition.getRetry());
        assertEquals(scacs, definition.getScacs());
        assertEquals(30, definition.getJobIntervalMinutes());
    }

    @Test
    void testDefaultRetryValue() {
        // Act
        ExternalServiceDefinition definition = new ExternalServiceDefinition();

        // Assert
        assertEquals(2, definition.getRetry());
    }

    @Test
    void testSetMscAuthServiceDefinition() {
        // Arrange
        ExternalServiceDefinition definition = new ExternalServiceDefinition();
        MscAuthServiceDefinition mscAuthDef = new MscAuthServiceDefinition();

        // Act
        definition.setMscAuthServiceDefinition(mscAuthDef);

        // Assert
        assertNotNull(definition.getMscAuthServiceDefinition());
        assertEquals(mscAuthDef, definition.getMscAuthServiceDefinition());
    }

    @Test
    void testSetZimAuthServiceDefinition() {
        // Arrange
        ExternalServiceDefinition definition = new ExternalServiceDefinition();
        ZimAuthServiceDefinition zimAuthDef = new ZimAuthServiceDefinition();

        // Act
        definition.setZimAuthServiceDefinition(zimAuthDef);

        // Assert
        assertNotNull(definition.getZimAuthServiceDefinition());
        assertEquals(zimAuthDef, definition.getZimAuthServiceDefinition());
    }

    @Test
    void testSetEvergreenAuthServiceDefinition() {
        // Arrange
        ExternalServiceDefinition definition = new ExternalServiceDefinition();
        EvergreenAuthServiceDefinition evergreenAuthDef = new EvergreenAuthServiceDefinition();

        // Act
        definition.setEvergreenAuthServiceDefinition(evergreenAuthDef);

        // Assert
        assertNotNull(definition.getEvergreenAuthServiceDefinition());
        assertEquals(evergreenAuthDef, definition.getEvergreenAuthServiceDefinition());
    }

    @Test
    void testNullValues() {
        // Arrange
        ExternalServiceDefinition definition = new ExternalServiceDefinition();

        // Act
        definition.setName(null);
        definition.setUri(null);
        definition.setMethod(null);
        definition.setHeaders(null);
        definition.setQueryParams(null);
        definition.setScacs(null);
        definition.setMscAuthServiceDefinition(null);
        definition.setZimAuthServiceDefinition(null);
        definition.setEvergreenAuthServiceDefinition(null);

        // Assert
        assertNull(definition.getName());
        assertNull(definition.getUri());
        assertNull(definition.getMethod());
        assertNull(definition.getHeaders());
        assertNull(definition.getQueryParams());
        assertNull(definition.getScacs());
        assertNull(definition.getMscAuthServiceDefinition());
        assertNull(definition.getZimAuthServiceDefinition());
        assertNull(definition.getEvergreenAuthServiceDefinition());
    }

    @Test
    void testEmptyCollections() {
        // Arrange
        ExternalServiceDefinition definition = new ExternalServiceDefinition();
        Map<String, String> emptyHeaders = new HashMap<>();
        Map<String, String> emptyParams = new HashMap<>();
        List<String> emptyScacs = Arrays.asList();

        // Act
        definition.setHeaders(emptyHeaders);
        definition.setQueryParams(emptyParams);
        definition.setScacs(emptyScacs);

        // Assert
        assertTrue(definition.getHeaders().isEmpty());
        assertTrue(definition.getQueryParams().isEmpty());
        assertTrue(definition.getScacs().isEmpty());
    }

    @Test
    void testMultipleHeaders() {
        // Arrange
        ExternalServiceDefinition definition = new ExternalServiceDefinition();
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer token");
        headers.put("Content-Type", "application/json");
        headers.put("Accept", "application/json");

        // Act
        definition.setHeaders(headers);

        // Assert
        assertEquals(3, definition.getHeaders().size());
        assertEquals("Bearer token", definition.getHeaders().get("Authorization"));
        assertEquals("application/json", definition.getHeaders().get("Content-Type"));
        assertEquals("application/json", definition.getHeaders().get("Accept"));
    }

    @Test
    void testMultipleQueryParams() {
        // Arrange
        ExternalServiceDefinition definition = new ExternalServiceDefinition();
        Map<String, String> params = new HashMap<>();
        params.put("from", "USNYC");
        params.put("to", "CNSHA");
        params.put("limit", "50");

        // Act
        definition.setQueryParams(params);

        // Assert
        assertEquals(3, definition.getQueryParams().size());
        assertEquals("USNYC", definition.getQueryParams().get("from"));
        assertEquals("CNSHA", definition.getQueryParams().get("to"));
        assertEquals("50", definition.getQueryParams().get("limit"));
    }

    @Test
    void testMultipleScacs() {
        // Arrange
        ExternalServiceDefinition definition = new ExternalServiceDefinition();
        List<String> scacs = Arrays.asList("MAEU", "MSCU", "HLCU", "COSU");

        // Act
        definition.setScacs(scacs);

        // Assert
        assertEquals(4, definition.getScacs().size());
        assertTrue(definition.getScacs().contains("MAEU"));
        assertTrue(definition.getScacs().contains("MSCU"));
        assertTrue(definition.getScacs().contains("HLCU"));
        assertTrue(definition.getScacs().contains("COSU"));
    }

    @Test
    void testMethodTypes() {
        // Arrange
        ExternalServiceDefinition getDef = new ExternalServiceDefinition();
        ExternalServiceDefinition postDef = new ExternalServiceDefinition();
        ExternalServiceDefinition putDef = new ExternalServiceDefinition();

        // Act
        getDef.setMethod("GET");
        postDef.setMethod("POST");
        putDef.setMethod("PUT");

        // Assert
        assertEquals("GET", getDef.getMethod());
        assertEquals("POST", postDef.getMethod());
        assertEquals("PUT", putDef.getMethod());
    }

    @Test
    void testRetryValues() {
        // Arrange
        ExternalServiceDefinition definition = new ExternalServiceDefinition();

        // Act & Assert
        definition.setRetry(0);
        assertEquals(0, definition.getRetry());

        definition.setRetry(1);
        assertEquals(1, definition.getRetry());

        definition.setRetry(10);
        assertEquals(10, definition.getRetry());

        definition.setRetry(-1);
        assertEquals(-1, definition.getRetry());
    }

    @Test
    void testJobIntervalMinutes() {
        // Arrange
        ExternalServiceDefinition definition = new ExternalServiceDefinition();

        // Act & Assert
        definition.setJobIntervalMinutes(5);
        assertEquals(5, definition.getJobIntervalMinutes());

        definition.setJobIntervalMinutes(60);
        assertEquals(60, definition.getJobIntervalMinutes());

        definition.setJobIntervalMinutes(1440); // 24 hours
        assertEquals(1440, definition.getJobIntervalMinutes());
    }

    @Test
    void testEquals() {
        // Arrange
        ExternalServiceDefinition def1 = new ExternalServiceDefinition();
        def1.setName("test");
        def1.setUri("http://test.com");
        def1.setMethod("GET");

        ExternalServiceDefinition def2 = new ExternalServiceDefinition();
        def2.setName("test");
        def2.setUri("http://test.com");
        def2.setMethod("GET");

        // Assert
        assertEquals(def1, def2);
    }

    @Test
    void testNotEquals() {
        // Arrange
        ExternalServiceDefinition def1 = new ExternalServiceDefinition();
        def1.setName("test1");

        ExternalServiceDefinition def2 = new ExternalServiceDefinition();
        def2.setName("test2");

        // Assert
        assertNotEquals(def1, def2);
    }

    @Test
    void testHashCode() {
        // Arrange
        ExternalServiceDefinition def1 = new ExternalServiceDefinition();
        def1.setName("test");
        def1.setUri("http://test.com");

        ExternalServiceDefinition def2 = new ExternalServiceDefinition();
        def2.setName("test");
        def2.setUri("http://test.com");

        // Assert
        assertEquals(def1.hashCode(), def2.hashCode());
    }

    @Test
    void testToString() {
        // Arrange
        ExternalServiceDefinition definition = new ExternalServiceDefinition();
        definition.setName("maersk");
        definition.setUri("http://api.maersk.com");
        definition.setMethod("GET");

        // Act
        String toString = definition.toString();

        // Assert
        assertNotNull(toString);
        assertTrue(toString.contains("maersk"));
        assertTrue(toString.contains("http://api.maersk.com"));
        assertTrue(toString.contains("GET"));
    }

    @Test
    void testCompleteConfiguration() {
        // Arrange & Act
        ExternalServiceDefinition definition = new ExternalServiceDefinition();
        definition.setName("complete-service");
        definition.setUri("https://api.example.com/v1/schedules");
        definition.setMethod("POST");
        
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer xyz");
        headers.put("Content-Type", "application/json");
        definition.setHeaders(headers);
        
        Map<String, String> params = new HashMap<>();
        params.put("origin", "USNYC");
        params.put("destination", "CNSHA");
        definition.setQueryParams(params);
        
        definition.setRetry(3);
        definition.setScacs(Arrays.asList("MAEU", "MSCU"));
        definition.setJobIntervalMinutes(15);
        
        MscAuthServiceDefinition mscAuth = new MscAuthServiceDefinition();
        definition.setMscAuthServiceDefinition(mscAuth);

        // Assert
        assertEquals("complete-service", definition.getName());
        assertEquals("https://api.example.com/v1/schedules", definition.getUri());
        assertEquals("POST", definition.getMethod());
        assertEquals(2, definition.getHeaders().size());
        assertEquals(2, definition.getQueryParams().size());
        assertEquals(3, definition.getRetry());
        assertEquals(2, definition.getScacs().size());
        assertEquals(15, definition.getJobIntervalMinutes());
        assertNotNull(definition.getMscAuthServiceDefinition());
    }
}
