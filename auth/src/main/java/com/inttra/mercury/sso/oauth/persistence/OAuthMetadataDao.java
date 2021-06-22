package com.inttra.mercury.sso.oauth.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;

public class OAuthMetadataDao extends DynamoDBCrudRepository<OAuthMetadata, DynamoHashAndSortKey<String, String>> {

    @Inject
    public OAuthMetadataDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig, DynamoRepositoryConfig
                .builder()
                .domainType(OAuthMetadata.class)
                .isFindAllUnpaginatedScanEnabled(true)
                .build());
    }
}
