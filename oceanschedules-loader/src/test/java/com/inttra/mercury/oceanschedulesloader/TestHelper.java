package com.inttra.mercury.oceanschedulesloader;

import com.inttra.mercury.oceanschedulesloader.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedulesloader.config.S3Config;

public class TestHelper {
    private static final S3Config s3Config = new S3Config(".",".",".",".",".",".",".");
    private static final ElasticSearchConfig elasticSearchConfig = new ElasticSearchConfig(".",".",".",".",".");

    public static S3Config getS3Config() {
        return s3Config;
    }

    public static ElasticSearchConfig getElasticSearchConfig() {
        return elasticSearchConfig;
    }
}
