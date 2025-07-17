package com.inttra.mercury.oceanschedules.process.aggregator.util;

import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.aggregator.config.OceanSchedulesAggregatorConfig;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigDefaultValues;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigKeys;
import org.apache.spark.SparkConf;

public class SparkUtils {

    private static final String SPARK_APP_NAME = "osAggregator";

    public static SparkConf createSparkConf(String scac, OceanSchedulesAggregatorConfig oceanSchedulesAggregatorConfig) {
        String appName = SPARK_APP_NAME + "_" + scac;
        SparkConf conf = new SparkConf().setAppName(appName).setMaster(SparkConfigDefaultValues.SPARK_MASTER.getDefaultValue());

        //conf.set(SparkConfigKeys.SPARK_DEBUG_MAXTOSTRINGFIELDS.getKey(), oceanSchedulesAggregatorConfig.getSparkConfig().getDebugMaxToStringFields());
        conf.set(SparkConfigKeys.SPARK_DRIVER_MAXRESULTSIZE.getKey(), oceanSchedulesAggregatorConfig.getSparkConfig().getDriverMaxResultSize());
        conf.set(SparkConfigKeys.SPARK_DRIVER_MEMORY.getKey(), oceanSchedulesAggregatorConfig.getSparkConfig().getDriverMemory());
        conf.set(SparkConfigKeys.SPARK_EXECUTOR_MEMORY.getKey(), oceanSchedulesAggregatorConfig.getSparkConfig().getExecutorMemory());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_FAST_UPLOAD.getKey(), oceanSchedulesAggregatorConfig.getSparkConfig().getHadoopFsS3aFastUpload());
        conf.set(SparkConfigKeys.SPARK_HADOOP_VALIDATEOUTPUTSPECS.getKey(), oceanSchedulesAggregatorConfig.getSparkConfig().getHadoopValidateOutputSpecs());
        conf.set(SparkConfigKeys.SPARK_KRYOSERIALIZER_BUFFER.getKey(), oceanSchedulesAggregatorConfig.getSparkConfig().getKryoserializerBuffer());
        conf.set(SparkConfigKeys.SPARK_EXECUTOR_INSTANCE.getKey(), oceanSchedulesAggregatorConfig.getSparkConfig().getExecutorInstance());
        conf.set(SparkConfigKeys.SPARK_EXECUTOR_CORES.getKey(), oceanSchedulesAggregatorConfig.getSparkConfig().getExecutorCores());
        if (!Strings.isNullOrEmpty(oceanSchedulesAggregatorConfig.getSparkConfig().getTempDir())) {
            conf.set(SparkConfigKeys.SPARK_LOCAL_TEMP.getKey(), oceanSchedulesAggregatorConfig.getSparkConfig().getTempDir());
        }

        // Non yaml configurable
        conf.set("spark.hadoop.mapreduce.fileoutputcommitter.algorithm.version", "2");
        conf.set("spark.hadoop.mapreduce.fileoutputcommitter.cleanup-failures.ignored", "true");
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_CONNECTION_MAX.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_CONNECTION_MAX.getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_THREADS_MAX.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_THREADS_MAX.getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_ATTEMPTS_MAXIMUM.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_ATTEMPTS_MAXIMUM.getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_SERIALIZER.getKey(), SparkConfigDefaultValues.SPARK_SERIALIZER.getDefaultValue());
        conf.set("spark.sql.jsonGenerator.ignoreNullFields", "false");
        conf.registerKryoClasses(new Class[]{PortPairSchedule.class});

        return conf;
    }
}
