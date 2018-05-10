package com.inttra.mercury.oceanschedules.process.common.spark;

public enum SparkConfigKeys {
    SPARK_DEBUG_MAXTOSTRINGFIELDS("spark.debug.maxToStringFields"),
    SPARK_DRIVER_MAXRESULTSIZE("spark.driver.maxResultSize"),
    SPARK_DRIVER_MEMORY("spark.driver.memory"),
    SPARK_EXECUTOR_MEMORY("spark.executor.memory"),
    SPARK_HADOOP_FS_S3A_ATTEMPTS_MAXIMUM("spark.hadoop.fs.s3a.attempts.maximum"),
    SPARK_HADOOP_FS_S3A_FAST_UPLOAD("spark.hadoop.fs.s3a.fast.upload"),
    SPARK_HADOOP_VALIDATEOUTPUTSPECS("spark.hadoop.validateOutputSpecs"),
    SPARK_KRYOSERIALIZER_BUFFER("spark.kryoserializer.buffer"),
    SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER("spark.hadoop.fs.s3a.aws.credentials.provider"),
    SPARK_SERIALIZER("spark.serializer"),
    SPARK_EXECUTOR_INSTANCE("spark.executor.instance"),
    SPARK_EXECUTOR_CORES("spark.executor.cores");

    private String key;

    SparkConfigKeys(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }
}
