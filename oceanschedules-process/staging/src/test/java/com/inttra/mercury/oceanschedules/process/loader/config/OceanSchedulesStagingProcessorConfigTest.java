package com.inttra.mercury.oceanschedules.process.loader.config;

import com.inttra.mercury.oceanschedules.process.loader.ModelHelper;
import com.inttra.mercury.oceanschedules.process.staging.config.AwsConfig;
import com.inttra.mercury.oceanschedules.process.staging.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.staging.config.S3Config;
import com.inttra.mercury.oceanschedules.process.staging.config.SparkConfig;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class OceanSchedulesStagingProcessorConfigTest {
    private OceanSchedulesLoaderConfig config = new OceanSchedulesLoaderConfig();

    @Test
    public void testSetEsConfig() {
        String fieldName = "esConfig";
        ElasticSearchConfig expectedValue = new ElasticSearchConfig();
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }
    @Test
    public void testGetEsConfig() {
        String fieldName = "esConfig";
        ElasticSearchConfig expectedValue = new ElasticSearchConfig();
        assertEquals(expectedValue, ModelHelper.get(config,fieldName, expectedValue));
    }

    @Test
    public void testSetS3Config() {
        String fieldName = "s3Config";
        S3Config expectedValue = new S3Config();
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }
    @Test
    public void testGetS3Config() {
        String fieldName = "s3Config";
        S3Config expectedValue = new S3Config();
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetAwsConfig() {
        String fieldName = "awsConfig";
        AwsConfig expectedValue = new AwsConfig();
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }
    @Test
    public void testGetAwsConfig() {
        String fieldName = "awsConfig";
        AwsConfig expectedValue = new AwsConfig();
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }

    @Test
    public void testSetSparkConfig() {
        String fieldName = "sparkConfig";
        SparkConfig expectedValue = new SparkConfig();
        assertEquals(expectedValue, ModelHelper.set(config, fieldName, expectedValue));
    }
    @Test
    public void testGetSparkConfig() {
        String fieldName = "sparkConfig";
        SparkConfig expectedValue = new SparkConfig();
        assertEquals(expectedValue, ModelHelper.get(config, fieldName, expectedValue));
    }
}