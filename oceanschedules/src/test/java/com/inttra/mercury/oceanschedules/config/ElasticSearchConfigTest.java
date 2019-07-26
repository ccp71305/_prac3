package com.inttra.mercury.oceanschedules.config;

import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;


@RunWith(JMockit.class)
public class ElasticSearchConfigTest {
    private static final String endpointUrl = "endPoint";
    private static final String region = "region";
    private static final String service = "service";
    private static final String username = "username";
    private static final String password = "password";
    private static final int connTimeoutMillis = 1;
    private static final int readTimeoutMillis = 2;

    private ElasticSearchConfig elasticSearchConfig;

    @Before
    public void setUp() {
        elasticSearchConfig = new ElasticSearchConfig();
        elasticSearchConfig.setEndpointUrl(endpointUrl);
        elasticSearchConfig.setConnTimeoutMillis(connTimeoutMillis);
        elasticSearchConfig.setPassword(password);
        elasticSearchConfig.setReadTimeoutMillis(readTimeoutMillis);
        elasticSearchConfig.setRegion(region);
        elasticSearchConfig.setService(service);
        elasticSearchConfig.setUsername(username);
    }


    @Test
    public void getEndpointUrl() {
        assertEquals(endpointUrl, elasticSearchConfig.getEndpointUrl());
    }

    @Test
    public void getRegion() {
        assertEquals(region, elasticSearchConfig.getRegion());
    }

    @Test
    public void getService() {
        assertEquals(service, elasticSearchConfig.getService());
    }

    @Test
    public void getUsername() {
        assertEquals(username, elasticSearchConfig.getUsername());
    }

    @Test
    public void getPassword() {
        assertEquals(password, elasticSearchConfig.getPassword());
    }

    @Test
    public void getConnTimeoutMillis() {
        assertEquals(connTimeoutMillis, elasticSearchConfig.getConnTimeoutMillis());
    }

    @Test
    public void getReadTimeoutMillis() {
        assertEquals(readTimeoutMillis, elasticSearchConfig.getReadTimeoutMillis());
    }

    @Test
    public void getDefaults() {
        ElasticSearchConfig eshConfig = new ElasticSearchConfig();
        assertNull(eshConfig.getEndpointUrl());
        assertNull(region, eshConfig.getRegion());
        assertEquals("es", eshConfig.getService());
        assertNull(username, eshConfig.getUsername());
        assertNull(password, eshConfig.getPassword());
        assertEquals(3000, eshConfig.getConnTimeoutMillis());
        assertEquals(3000, eshConfig.getReadTimeoutMillis());
    }
}