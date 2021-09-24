package com.inttra.mercury.auth.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;

import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.sso.saml.model.SAMLMetadata.IDENTITY_PROVIDER_NAME_INDEX;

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

    public Optional<SAMLMetadata> findByIDPProviderName(String idpProviderName) {
        List<SAMLMetadata> samlMetadataList =  query(IDENTITY_PROVIDER_NAME_INDEX, idpProviderName, null,
                "idpProviderName = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
        return (samlMetadataList != null && !samlMetadataList.isEmpty()) ?
                samlMetadataList.stream().findFirst() : Optional.empty();
    }
}
