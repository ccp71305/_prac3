package com.inttra.mercury.sso.oauth.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.sso.oauth.model.OAuthMetadata.AUTHENTICATION_PROVIDER_NAME_INDEX;


public class OAuthMetadataDao extends DynamoDBCrudRepository<OAuthMetadata, DynamoHashAndSortKey<String, String>> {

    @Inject
    public OAuthMetadataDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig, DynamoRepositoryConfig
                .builder()
                .domainType(OAuthMetadata.class)
                .isFindAllUnpaginatedScanEnabled(true)
                .build());
    }

    public Optional<OAuthMetadata> findByAuthenticationProviderName(String authenticationProviderName) {
        List<OAuthMetadata> oAuthMetadataList =  query(AUTHENTICATION_PROVIDER_NAME_INDEX, authenticationProviderName, null,
                "authenticationProviderName = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
        return (oAuthMetadataList != null && !oAuthMetadataList.isEmpty()) ?
                oAuthMetadataList.stream().findFirst() : Optional.empty();
    }
}
