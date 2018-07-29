package com.inttra.mercury.oceanschedules.process.common.spark;

public enum SparkConfigDefaultValues {
    SPARK_MASTER("local[*]"),
    SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER("org.apache.hadoop.fs.s3a.SimpleAWSCredentialsProvider, com.amazonaws.auth.DefaultAWSCredentialsProviderChain"),
    SPARK_SERIALIZER("org.apache.spark.serializer.KryoSerializer"),
    SPARK_HADOOP_FS_S3A_CONNECTION_MAX("2500")
    ;

    private String defaultValue;

    SparkConfigDefaultValues(String defaultValue) {
        this.defaultValue = defaultValue;
    }

    public String getDefaultValue() {
        return defaultValue;
    }
}