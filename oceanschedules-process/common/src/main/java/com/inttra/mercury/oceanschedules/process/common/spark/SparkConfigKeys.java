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
    SPARK_EXECUTOR_INSTANCE("spark.executor.instance"),// outdated in spark 3.4.0
    SPARK_EXECUTOR_INSTANCES("spark.executor.instances"),
    SPARK_EXECUTOR_CORES("spark.executor.cores"),
    SPARK_LOCAL_TEMP("spark.local.dir"),
    ES_RESOURCE("es.resource"),
    ES_NODES("es.nodes"),
    ES_NODES_WAN_ONLY("es.nodes.wan.only"),
    ES_NODES_DISCOVERY("es.nodes.discovery"),
    ES_NODES_INGEST_ONLY("es.nodes.ingest.only"),
    SPARK_HADOOP_FS_S3A_CONNECTION_MAX("spark.hadoop.fs.s3a.connection.maximum"),
    SPARK_HADOOP_FS_S3A_CONNECTION_ESTABLISH_TIMEOUT("spark.hadoop.fs.s3a.connection.establish.timeout"),
    SPARK_HADOOP_FS_S3A_CONNECTION_TIMEOUT("spark.hadoop.fs.s3a.connection.timeout"),
    SPARK_HADOOP_FS_S3A_THREADS_MAX("spark.hadoop.fs.s3a.threads.max"),
    SPARK_HADOOP_FS_S3A_MULTIPART_SIZE("spark.hadoop.fs.s3a.multipart.size"),
    SPARK_HADOOP_FS_S3A_BLOCK_SIZE("spark.hadoop.fs.s3a.block.size"),
    SPARK_HADOOP_FS_S3A_FAST_UPLOAD_ACTIVE_BLOCKS("spark.hadoop.fs.s3a.fast.upload.active.blocks"),
    SPARK_HADOOP_MAPREDUCE_FILEOUTPUTCOMMITTER_CLEANUP_FAILURES_IGNORED("spark.hadoop.mapreduce.fileoutputcommitter.cleanup-failures.ignored")

    ;

    public final String key;

    SparkConfigKeys(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }
}
