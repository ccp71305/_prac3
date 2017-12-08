package com.inttra.mercury.oceanschedulesloader;

import com.inttra.mercury.oceanschedulesloader.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedulesloader.config.S3Config;

public class TestHelper {
    private static final S3Config s3Config = new S3Config();
    private static final ElasticSearchConfig elasticSearchConfig = new ElasticSearchConfig();
    static{
        s3Config.setS3BucketPath(".");
        s3Config.setS3OSCarrierDataObjectName(".");
        s3Config.setFileStashLocation(".");
        s3Config.setS3ConfigBucketPath(".");
        s3Config.setS3ServiceTranshipmentObjectName(".");
        s3Config.setS3CarrierExcludeObjectName(".");
        s3Config.setS3TranshipmentObjectName(".");

        elasticSearchConfig.setEs_node(".");
        elasticSearchConfig.setEs_port(".");
        elasticSearchConfig.setEs_resource(".");
        elasticSearchConfig.setEs_index_alias(".");
        elasticSearchConfig.setEs_index_base_name(".");
        elasticSearchConfig.setRequires_authorization(false);
    }


    public static S3Config getS3Config() {
        return s3Config;
    }

    public static ElasticSearchConfig getElasticSearchConfig() {
        return elasticSearchConfig;
    }
}
