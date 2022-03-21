package com.inttra.mercury.oceanschedules.process.common.spark;

public enum SparkConfigDefaultValues {
    SPARK_MASTER("local[*]"),
    SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER("com.amazonaws.auth.profile.ProfileCredentialsProvider," +
                                                "com.amazonaws.auth.InstanceProfileCredentialsProvider," +
                                                "org.apache.hadoop.fs.s3a.SimpleAWSCredentialsProvider," +
                                                "com.amazonaws.auth.EnvironmentVariableCredentialsProvider"),
    SPARK_SERIALIZER("org.apache.spark.serializer.KryoSerializer"),
    SPARK_HADOOP_FS_S3A_CONNECTION_MAX("256"),
    SPARK_HADOOP_FS_S3A_CONNECTION_ESTABLISH_TIMEOUT("60000"), // 1 minute to make connection
    SPARK_HADOOP_FS_S3A_CONNECTION_TIMEOUT("300000"), // 5 minute socket timeout
    SPARK_HADOOP_FS_S3A_THREADS_MAX("128"),
    SPARK_HADOOP_FS_S3A_MULTIPART_SIZE("256M"),
    SPARK_HADOOP_FS_S3A_BLOCK_SIZE("256M"),
    SPARK_HADOOP_FS_S3A_FAST_UPLOAD_ACTIVE_BLOCKS("4"),
    SPARK_HADOOP_FS_S3A_ATTEMPTS_MAXIMUM("25"),
    SPARK_HADOOP_MAPREDUCE_FILEOUTPUTCOMMITTER_CLEANUP_FAILURES_IGNORED("true")
    ;

    private String defaultValue;

    SparkConfigDefaultValues(String defaultValue) {
        this.defaultValue = defaultValue;
    }

    public String getDefaultValue() {
        return defaultValue;
    }
}