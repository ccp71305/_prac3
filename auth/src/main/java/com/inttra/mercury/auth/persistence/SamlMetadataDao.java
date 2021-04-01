package com.inttra.mercury.auth.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;

import java.util.Optional;

public class SamlMetadataDao extends DynamoDBCrudRepository<SAMLMetadata, DynamoHashKey<String>> {

    @Inject
    public SamlMetadataDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig, DynamoRepositoryConfig
                .builder()
                .domainType(SAMLMetadata.class)
                .isFindAllUnpaginatedScanEnabled(true)
                .build());
    }

    public Optional<SAMLMetadata> findOne(String entityId) {
        return findOne(SAMLMetadata.builder().entityId(entityId).build());
    }
}
