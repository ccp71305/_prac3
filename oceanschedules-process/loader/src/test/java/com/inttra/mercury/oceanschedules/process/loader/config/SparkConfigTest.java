package com.inttra.mercury.oceanschedules.process.loader.config;

import com.inttra.mercury.oceanschedules.process.loader.ModelHelper;
import mockit.integration.junit4.JMockit;
import static org.junit.Assert.assertEquals;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(JMockit.class)
public class SparkConfigTest {

    private SparkConfig config = new SparkConfig();

    @Test
    public void testSetHadoopFsS3aAttemptsMaximum() {
        String fieldName = "hadoopFsS3aAttemptsMaximum";
        String expectedValue = "5";
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }

    @Test
    public void testGetHadoopFsS3aAttemptsMaximum() {
        String fieldName = "hadoopFsS3aAttemptsMaximum";
        String expectedValue = "5";
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetDriverMaxResultSize() {
        String expectedValue = "driverMaxResultSize";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetDriverMaxResultSize() {
        String expectedValue = "driverMaxResultSize";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetHadoopValidateOutputSpecs() {
        String fieldName = "hadoopValidateOutputSpecs";
        String expectedValue = Boolean.TRUE.toString();
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }

    @Test
    public void testGetHadoopValidateOutputSpecs() {
        String fieldName = "hadoopValidateOutputSpecs";
        String expectedValue = Boolean.TRUE.toString();
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetExecutorMemory() {
        String expectedValue = "executorMemory";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetExecutorMemory() {
        String expectedValue = "executorMemory";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetDriverMemory() {
        String expectedValue = "driverMemory";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetDriverMemory() {
        String expectedValue = "driverMemory";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetDebugMaxToStringFields() {
        String fieldName = "debugMaxToStringFields";
        String expectedValue = "5";
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }

    @Test
    public void testGetDebugMaxToStringFields() {
        String fieldName = "debugMaxToStringFields";
        String expectedValue = "5";
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetHadoopFsS3aFastUpload() {
        String fieldName = "hadoopFsS3aFastUpload";
        String expectedValue = Boolean.TRUE.toString();
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }

    @Test
    public void testGetHadoopFsS3aFastUpload() {
        String fieldName = "hadoopFsS3aFastUpload";
        String expectedValue = Boolean.TRUE.toString();
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetKryoserializerBuffer() {
        String expectedValue = "kryoserializerBuffer";
        assertEquals(expectedValue, ModelHelper.set(config, expectedValue, expectedValue));
    }

    @Test
    public void testGetKryoserializerBuffer() {
        String expectedValue = "kryoserializerBuffer";
        assertEquals(expectedValue, ModelHelper.get(config, expectedValue, expectedValue));
    }

    @Test
    public void testSetExecutorInstance() {
        String fieldName = "executorInstance";
        String expectedValue = "5";
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }

    @Test
    public void testGetExecutorInstance() {
        String fieldName = "executorInstance";
        String expectedValue = "5";
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetExecutorCores() {
        String fieldName = "executorCores";
        String expectedValue = "5";
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }

    @Test
    public void testGetExecutorCores() {
        String fieldName = "executorCores";
        String expectedValue = "5";
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetOutputPartitionCount() {
        String fieldName = "outputPartitionCount";
        Integer expectedValue = 5;
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }

    @Test
    public void testGetOutputPartitionCount() {
        String fieldName = "outputPartitionCount";
        Integer expectedValue = 5;
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetLocalTempDir() {
        String fieldName = "localTempDir";
        String expectedValue = "/tmp";
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }

    @Test
    public void testGetLocalTempDir() {
        String fieldName = "localTempDir";
        String expectedValue = "/tmp2";
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }
}
