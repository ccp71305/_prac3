package com.inttra.mercury.oceanschedules.process.loader.config;

import com.inttra.mercury.oceanschedules.process.loader.ModelHelper;
import com.inttra.mercury.oceanschedules.process.staging.config.ElasticSearchConfig;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ElasticSearchConfigTest {
    private ElasticSearchConfig config = new ElasticSearchConfig();

    @Test
    public void testSetEsNode() {
        String expectedValue = "esNode";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }
    @Test
    public void testGetEsNode() {
        String expectedValue = "esNode";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetEsPort() {
        String expectedValue = "esPort";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }
    @Test
    public void testGetEsPort() {
        String expectedValue = "esPort";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetEsResource() {
        String expectedValue = "esResource";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }
    @Test
    public void testGetEsResource() {
        String expectedValue = "esResource";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetEsIndexAlias() {
        String expectedValue = "esIndexAlias";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }
    @Test
    public void testGetEsIndexAlias() {
        String expectedValue = "esIndexAlias";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetEsIndexBaseName() {
        String expectedValue = "esIndexBaseName";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }
    @Test
    public void testGetEsIndexBaseName() {
        String expectedValue = "esIndexBaseName";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetEsRequiresAuthorization() {
        String fieldName = "esRequiresAuthorization";
        Boolean expectedValue = Boolean.TRUE;
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }
    @Test
    public void testGetEsRequiresAuthorization() {
        String fieldName = "esRequiresAuthorization";
        Boolean expectedValue = Boolean.TRUE;
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

}