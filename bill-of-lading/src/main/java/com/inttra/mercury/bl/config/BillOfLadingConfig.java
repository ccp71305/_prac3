package com.inttra.mercury.bl.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import lombok.Data;

@Data
public class BillOfLadingConfig extends ApplicationConfiguration {
    private DynamoDbConfig dynamoDbConfig;
    private ElasticsearchConfig elasticsearchConfig;
    private String eblJsonS3ArchiveBucket;
    private String eblEtlS3ArchiveBucket;
}
