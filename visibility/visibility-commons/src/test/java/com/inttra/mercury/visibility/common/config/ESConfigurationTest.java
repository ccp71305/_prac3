package com.inttra.mercury.visibility.common.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ESConfigurationTest {

    ESConfiguration config = new ESConfiguration();

    @Test
    void setEndpointUrl() {
        config.setEndpointUrl(null);
        assertNull(config.getEndpointUrl());
        config.setEndpointUrl("http://localhost:9200");
        assertEquals("http://localhost:9200", config.getEndpointUrl());
    }

    @Test
    void setRegion() {
        config.setRegion(null);
        assertNull(config.getRegion());
        config.setRegion("us-east-1");
        assertEquals("us-east-1", config.getRegion());
    }

    @Test
    void setService() {
        config.setService(null);
        assertNull(config.getService());
        config.setService("http://localhost:9200");
        assertEquals("http://localhost:9200", config.getService());

    }

    @Test
    void setUsername() {
        config.setUsername(null);
        assertNull(config.getUsername());
        config.setUsername("http://localhost:9200");
        assertEquals("http://localhost:9200", config.getUsername());
    }

    @Test
    void setPassword() {
        config.setPassword(null);
        assertNull(config.getPassword());
        config.setPassword("http://localhost:9200");
        assertEquals("http://localhost:9200", config.getPassword());
    }

    @Test
    void setNumberOfShards() {
        config.setNumberOfShards(null);
        assertNull(config.getNumberOfShards());
        config.setNumberOfShards(1);
        assertEquals(1, config.getNumberOfShards());
    }

    @Test
    void setNumberOfReplicas() {
        config.setNumberOfReplicas(null);
        assertNull(config.getNumberOfReplicas());
        config.setNumberOfReplicas(1);
        assertEquals(1, config.getNumberOfReplicas());
    }

    @Test
    void setIndexingEnabled() {
        config.setIndexingEnabled(false);
        assertFalse(config.isIndexingEnabled());
        config.setIndexingEnabled(true);
        assertTrue(config.isIndexingEnabled());
    }

    @Test
    void setConnTimeoutMillis() {
        config.setConnTimeoutMillis(0);
        assertEquals(0, config.getConnTimeoutMillis());
        config.setConnTimeoutMillis(1);
        assertEquals(1, config.getConnTimeoutMillis());
    }

    @Test
    void setReadTimeoutMillis() {
        config.setReadTimeoutMillis(0);
        assertEquals(0, config.getReadTimeoutMillis());
        config.setReadTimeoutMillis(1);
        assertEquals(1, config.getReadTimeoutMillis());
    }

    @Test
    void setMaxRetries() {
        config.setMaxRetries(0);
        assertEquals(0, config.getMaxRetries());
        config.setMaxRetries(1);
        assertEquals(1, config.getMaxRetries());
    }
}