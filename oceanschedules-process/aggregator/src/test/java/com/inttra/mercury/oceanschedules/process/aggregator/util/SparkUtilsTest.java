package com.inttra.mercury.oceanschedules.process.aggregator.util;

import com.inttra.mercury.oceanschedules.process.aggregator.config.OceanSchedulesAggregatorConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.config.SparkConfig;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigKeys;
import org.apache.spark.SparkConf;
import org.junit.Assert;
import org.junit.Test;

public class SparkUtilsTest {

    /**
     * Test class for the SparkUtils utility class.
     * This suite tests the createSparkConf method, which creates a SparkConf configuration object
     * by utilizing the provided SCAC code and OceanSchedulesAggregatorConfig settings.
     */

    @Test
    public void testCreateSparkConf_withValidConfig_shouldSetExpectedAppName() {
        String scac = "TEST_SCAC";
        OceanSchedulesAggregatorConfig config = createValidOceanSchedulesAggregatorConfig();

        SparkConf sparkConf = SparkUtils.createSparkConf(scac, config);

        Assert.assertEquals("osAggregator_TEST_SCAC", sparkConf.get("spark.app.name"));
    }

    @Test
    public void testCreateSparkConf_withValidConfig_shouldSetMandatorySparkProperties() {
        String scac = "TEST_SCAC";
        OceanSchedulesAggregatorConfig config = createValidOceanSchedulesAggregatorConfig();

        SparkConf sparkConf = SparkUtils.createSparkConf(scac, config);

        Assert.assertEquals("256m", sparkConf.get(SparkConfigKeys.SPARK_DRIVER_MAXRESULTSIZE.getKey()));
        Assert.assertEquals("4g", sparkConf.get(SparkConfigKeys.SPARK_DRIVER_MEMORY.getKey()));
        Assert.assertEquals("2g", sparkConf.get(SparkConfigKeys.SPARK_EXECUTOR_MEMORY.getKey()));
        Assert.assertEquals("true", sparkConf.get(SparkConfigKeys.SPARK_HADOOP_FS_S3A_FAST_UPLOAD.getKey()));
        Assert.assertEquals("true", sparkConf.get(SparkConfigKeys.SPARK_HADOOP_VALIDATEOUTPUTSPECS.getKey()));
        Assert.assertEquals("64k", sparkConf.get(SparkConfigKeys.SPARK_KRYOSERIALIZER_BUFFER.getKey()));
        Assert.assertEquals("2", sparkConf.get(SparkConfigKeys.SPARK_EXECUTOR_INSTANCE.getKey()));
        Assert.assertEquals("4", sparkConf.get(SparkConfigKeys.SPARK_EXECUTOR_CORES.getKey()));
    }

    @Test
    public void testCreateSparkConf_withValidTempDir_shouldSetTempDirProperty() {
        String scac = "TEST_SCAC";
        OceanSchedulesAggregatorConfig config = createValidOceanSchedulesAggregatorConfig();
        config.getSparkConfig().setTempDir("/tmp/spark");

        SparkConf sparkConf = SparkUtils.createSparkConf(scac, config);

        Assert.assertEquals("/tmp/spark", sparkConf.get(SparkConfigKeys.SPARK_LOCAL_TEMP.getKey()));
    }

    @Test
    public void testCreateSparkConf_withNullTempDir_shouldNotSetTempDirProperty() {
        String scac = "TEST_SCAC";
        OceanSchedulesAggregatorConfig config = createValidOceanSchedulesAggregatorConfig();
        config.getSparkConfig().setTempDir(null);

        SparkConf sparkConf = SparkUtils.createSparkConf(scac, config);

        Assert.assertFalse(sparkConf.contains(SparkConfigKeys.SPARK_LOCAL_TEMP.getKey()));
    }

    private OceanSchedulesAggregatorConfig createValidOceanSchedulesAggregatorConfig() {
        OceanSchedulesAggregatorConfig config = new OceanSchedulesAggregatorConfig();
        SparkConfig sparkConfig = new SparkConfig();

        sparkConfig.setDriverMaxResultSize("256m");
        sparkConfig.setDriverMemory("4g");
        sparkConfig.setExecutorMemory("2g");
        sparkConfig.setHadoopFsS3aFastUpload("true");
        sparkConfig.setHadoopValidateOutputSpecs("true");
        sparkConfig.setKryoserializerBuffer("64k");
        sparkConfig.setExecutorInstance("2");
        sparkConfig.setExecutorCores("4");
        sparkConfig.setTempDir(null); // default to null for flexibility in tests

        config.setSparkConfig(sparkConfig);
        return config;
    }
}