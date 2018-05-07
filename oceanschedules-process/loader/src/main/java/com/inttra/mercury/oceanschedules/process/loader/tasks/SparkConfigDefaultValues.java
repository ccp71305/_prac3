package com.inttra.mercury.oceanschedules.process.loader.tasks;

public enum SparkConfigDefaultValues {
    SPARK_MASTER("local[*]"),
    SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER("org.apache.hadoop.fs.s3a.SimpleAWSCredentialsProvider, com.amazonaws.auth.DefaultAWSCredentialsProviderChain"),
    SPARK_SERIALIZER("org.apache.spark.serializer.KryoSerializer");

    private String defaultValue;

    SparkConfigDefaultValues(String defaultValue) {
        this.defaultValue = defaultValue;
    }

    public String getDefaultValue() {
        return defaultValue;
    }
}