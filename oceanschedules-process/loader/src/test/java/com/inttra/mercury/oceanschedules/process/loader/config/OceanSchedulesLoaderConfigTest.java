package com.inttra.mercury.oceanschedules.process.loader.config;

import mockit.Deencapsulation;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class OceanSchedulesLoaderConfigTest {
    private OceanSchedulesLoaderConfig config = new OceanSchedulesLoaderConfig();

    @Test
    public void testSetEsNode() {
        String expectedValue = "esNode";
        assertEquals(expectedValue, set(expectedValue, expectedValue));
    }
    @Test
    public void testGetEsNode() {
        String expectedValue = "esNode";
        assertEquals(expectedValue, get(expectedValue, expectedValue));
    }

    @Test
    public void testSetEsPort() {
        String expectedValue = "esPort";
        assertEquals(expectedValue, set(expectedValue, expectedValue));
    }
    @Test
    public void testGetEsPort() {
        String expectedValue = "esPort";
        assertEquals(expectedValue, get(expectedValue, expectedValue));
    }

    @Test
    public void testSetEsResource() {
        String expectedValue = "esResource";
        assertEquals(expectedValue, set(expectedValue, expectedValue));
    }
    @Test
    public void testGetEsResource() {
        String expectedValue = "esResource";
        assertEquals(expectedValue, get(expectedValue, expectedValue));
    }

    @Test
    public void testSetEsIndexAlias() {
        String expectedValue = "esIndexAlias";
        assertEquals(expectedValue, set(expectedValue, expectedValue));
    }
    @Test
    public void testGetEsIndexAlias() {
        String expectedValue = "esIndexAlias";
        assertEquals(expectedValue, get(expectedValue, expectedValue));
    }

    @Test
    public void testSetEsIndexBaseName() {
        String expectedValue = "esIndexBaseName";
        assertEquals(expectedValue, set(expectedValue, expectedValue));
    }
    @Test
    public void testGetEsIndexBaseName() {
        String expectedValue = "esIndexBaseName";
        assertEquals(expectedValue, get(expectedValue, expectedValue));
    }

    @Test
    public void testSetEsRequiresAuthorization() {
        String fieldName = "esRequiresAuthorization";
        Boolean expectedValue = Boolean.TRUE;
        assertEquals(expectedValue, set(fieldName, expectedValue));
    }
    @Test
    public void testGetEsRequiresAuthorization() {
        String fieldName = "esRequiresAuthorization";
        Boolean expectedValue = Boolean.TRUE;
        assertEquals(expectedValue, get(fieldName, expectedValue));
    }

    @Test
    public void testSetS3WorkspaceBucket() {
        String expectedValue = "s3WorkspaceBucket";
        assertEquals(expectedValue, set(expectedValue, expectedValue));
    }
    @Test
    public void testGetS3WorkspaceBucket() {
        String expectedValue = "s3WorkspaceBucket";
        assertEquals(expectedValue, get(expectedValue, expectedValue));
    }

    @Test
    public void testSetS3StagingPath() {
        String expectedValue = "s3StagingPath";
        assertEquals(expectedValue, set(expectedValue, expectedValue));
    }
    @Test
    public void testGetS3StagingPath() {
        String expectedValue = "s3StagingPath";
        assertEquals(expectedValue, get(expectedValue, expectedValue));
    }

    @Test
    public void testSetS3CurrentPath() {
        String expectedValue = "s3CurrentPath";
        assertEquals(expectedValue, set(expectedValue, expectedValue));
    }
    @Test
    public void testGetS3CurrentPath() {
        String expectedValue = "s3CurrentPath";
        assertEquals(expectedValue, get(expectedValue, expectedValue));
    }

    @Test
    public void testSetS3DeltaPath() {
        String expectedValue = "s3DeltaPath";
        assertEquals(expectedValue, set(expectedValue, expectedValue));
    }
    @Test
    public void testGetS3DeltaPath() {
        String expectedValue = "s3DeltaPath";
        assertEquals(expectedValue, get(expectedValue, expectedValue));
    }

    @Test
    public void testSetS3ConfigBucket() {
        String expectedValue = "s3ConfigBucket";
        assertEquals(expectedValue, set(expectedValue, expectedValue));
    }
    @Test
    public void testGetS3ConfigBucket() {
        String expectedValue = "s3ConfigBucket";
        assertEquals(expectedValue, get(expectedValue, expectedValue));
    }

    @Test
    public void testSetS3ServiceTranshipment() {
        String expectedValue = "s3ServiceTranshipment";
        assertEquals(expectedValue, set(expectedValue, expectedValue));
    }
    @Test
    public void testGetS3ServiceTranshipment() {
        String expectedValue = "s3ServiceTranshipment";
        assertEquals(expectedValue, get(expectedValue, expectedValue));
    }

    @Test
    public void testSetInQueueUrl() {
        String expectedValue = "inQueueUrl";
        assertEquals(expectedValue, set(expectedValue, expectedValue));
    }
    @Test
    public void testGetInQueueUrl() {
        String expectedValue = "inQueueUrl";
        assertEquals(expectedValue, get(expectedValue, expectedValue));
    }

    @Test
    public void testSetWaitTimeSeconds() {
        String fieldName = "waitTimeSeconds";
        Integer expectedValue = 1;
        assertEquals(expectedValue, set(fieldName, expectedValue));
    }
    @Test
    public void testGetWaitTimeSeconds() {
        String fieldName = "waitTimeSeconds";
        Integer expectedValue = 1;
        assertEquals(expectedValue, get(fieldName, expectedValue));
    }

    @Test
    public void testSetMaxNumberOfMessages() {
        String fieldName = "maxNumberOfMessages";
        Integer expectedValue = 1;
        assertEquals(expectedValue, set(fieldName, expectedValue));
    }
    @Test
    public void testGetMaxNumberOfMessages() {
        String fieldName = "maxNumberOfMessages";
        Integer expectedValue = 1;
        assertEquals(expectedValue, get(fieldName, expectedValue));
    }

    private Object get(String fieldName, Object expectedValue) {
        Deencapsulation.setField(config, fieldName, expectedValue);
        String getMethod = "get" + fieldName.substring(0,1).toUpperCase() + fieldName.substring(1);
        return Deencapsulation.invoke(config, getMethod);
    }

    private Object set(String fieldName, Object expectedValue) {
        String setMethod = "set" + fieldName.substring(0,1).toUpperCase() + fieldName.substring(1);
        Deencapsulation.invoke(config, setMethod, expectedValue);
        return Deencapsulation.getField(config, fieldName);
    }

}