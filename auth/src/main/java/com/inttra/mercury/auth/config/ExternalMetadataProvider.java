package com.inttra.mercury.auth.config;

import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.common.base.Strings;
import com.inttra.mercury.auth.persistence.SamlMetadataDao;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;

@Slf4j
public class ExternalMetadataProvider {

    private SamlMetadataDao metadataDao;

    public ExternalMetadataProvider(DynamoDbConfig dbConfig) {
        AmazonDynamoDB client;
        if (!Strings.isNullOrEmpty(dbConfig.getRegionEndpoint()) && !Strings.isNullOrEmpty(dbConfig.getSigningRegion())) {
            client = AmazonDynamoDBClientBuilder.standard()
                    .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration(dbConfig.getRegionEndpoint(),
                            dbConfig.getSigningRegion())).build();
        } else {
            client = AmazonDynamoDBClientBuilder.standard().build();
        }

        final String prefix = dbConfig.getEnvironment() + "_";
        final DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
                .withTableNameOverride(withTableNamePrefix(prefix))
                .build();
        final DynamoDBMapper mapper = new DynamoDBMapper(client, dynamoDBMapperConfig);

        metadataDao = new SamlMetadataDao(mapper, dynamoDBMapperConfig);

    }

    public List<SAMLMetadata> getAllMetadata() {
        List<SAMLMetadata> result =  metadataDao.findAll();
        return result.stream().filter(SAMLMetadata::isActive).collect(Collectors.toList());
    }
}
