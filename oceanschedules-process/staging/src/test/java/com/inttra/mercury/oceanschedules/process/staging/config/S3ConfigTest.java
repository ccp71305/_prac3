package com.inttra.mercury.oceanschedules.process.staging.config;

import com.inttra.mercury.oceanschedules.process.staging.ModelHelper;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class S3ConfigTest {

    private S3Config config = new S3Config();

    @Test
    public void testSetS3WorkspaceBucket() {
        String expectedValue = "s3WorkspaceBucket";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetS3WorkspaceBucket() {
        String expectedValue = "s3WorkspaceBucket";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetS3StagingPath() {
        String expectedValue = "s3StagingPath";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetS3StagingPath() {
        String expectedValue = "s3StagingPath";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetS3CurrentPath() {
        String expectedValue = "s3CurrentPath";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetS3CurrentPath() {
        String expectedValue = "s3CurrentPath";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetS3DeltaPath() {
        String expectedValue = "s3DeltaPath";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetS3DeltaPath() {
        String expectedValue = "s3DeltaPath";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetS3ConfigBucket() {
        String expectedValue = "s3ConfigBucket";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetS3ConfigBucket() {
        String expectedValue = "s3ConfigBucket";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetS3ServiceTranshipment() {
        String expectedValue = "s3ServiceTranshipment";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetS3ServiceTranshipment() {
        String expectedValue = "s3ServiceTranshipment";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetS3LoaderPath() {
        String expectedValue = "s3StagingTempPath";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetS3LoaderPath() {
        String expectedValue = "s3StagingTempPath";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetS3LoaderArchivePath() {
        String expectedValue = "s3StagingArchivePath";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetS3LoaderArchivePath() {
        String expectedValue = "s3StagingArchivePath";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }
}
