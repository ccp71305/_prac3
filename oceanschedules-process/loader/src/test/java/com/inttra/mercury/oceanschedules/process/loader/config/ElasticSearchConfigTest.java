package com.inttra.mercury.oceanschedules.process.loader.config;

import com.inttra.mercury.oceanschedules.process.loader.ModelHelper;
import mockit.integration.junit4.JMockit;
import static org.junit.Assert.assertEquals;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(JMockit.class)
public class ElasticSearchConfigTest {

    private ElasticSearchConfig config = new ElasticSearchConfig();

    @Test
    public void testSetSndpointUrl() {
        String expectedValue = "endpointUrl";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetSndpointUrl() {
        String expectedValue = "endpointUrl";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetRegion() {
        String expectedValue = "region";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetRegion() {
        String expectedValue = "region";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetService() {
        String expectedValue = "service";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetService() {
        String expectedValue = "service";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetUsername() {
        String expectedValue = "username";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetUsername() {
        String expectedValue = "username";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetPassword() {
        String expectedValue = "password";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetPassword() {
        String expectedValue = "password";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetNumberOfShards() {
        String fieldName = "numberOfShards";
        Integer expectedValue = 2;
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }

    @Test
    public void testGetNumberOfShards() {
        String fieldName = "numberOfShards";
        Integer expectedValue = 2;
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetNumberOfReplicas() {
        String fieldName = "numberOfReplicas";
        Integer expectedValue = 2;
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }

    @Test
    public void testGetNumberOfReplicas() {
        String fieldName = "numberOfReplicas";
        Integer expectedValue = 2;
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetEsAliasName() {
        String expectedValue = "esAliasName";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetEsAliasName() {
        String expectedValue = "esAliasName";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetEsIndexPrefix() {
        String expectedValue = "esIndexPrefix";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetEsIndexPrefix() {
        String expectedValue = "esIndexPrefix";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetEsResourceType() {
        String expectedValue = "esResourceType";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetEsResourceType() {
        String expectedValue = "esResourceType";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetEsPort() {
        String fieldName = "esPort";
        Integer expectedValue = 5;
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testGetEsPort() {
        String fieldName = "esPort";
        Integer expectedValue = 15;
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetMaxRetries() {
        String fieldName = "maxRetries";
        Integer expectedValue = 5;
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testGetMaxRetries() {
        String fieldName = "maxRetries";
        Integer expectedValue = 15;
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetConnTimeoutMillis() {
        String fieldName = "connTimeoutMillis";
        Integer expectedValue = 5;
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testGetConnTimeoutMillis() {
        String fieldName = "connTimeoutMillis";
        Integer expectedValue = 15;
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetReadTimeoutMillis() {
        String fieldName = "readTimeoutMillis";
        Integer expectedValue = 5;
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testGetReadTimeoutMillis() {
        String fieldName = "readTimeoutMillis";
        Integer expectedValue = 15;
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }
}
