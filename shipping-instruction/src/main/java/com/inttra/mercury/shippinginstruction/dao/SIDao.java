package com.inttra.mercury.shippinginstruction.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class SIDao extends DynamoDBCrudRepository<SIVersion, DynamoHashAndSortKey<String, String>> {

    @Inject
    public SIDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(SIVersion.class)
                        .build()
        );
    }

    public SIVersion load(String id, String rangeKey) {
        return dynamoDBMapper.load(SIVersion.class, id, rangeKey);
    }

    public List<SIVersion> findByInttraReferenceNumber(String inttraReferenceNumber) {
        List<SIVersion> details = query(SIVersion.INTTRA_REFERENCE_NUMBER_INDEX, inttraReferenceNumber,
                null, "siInttraReferenceNumber = :hashKeyValue");
        return findBySIs(details.stream().map(SIVersion::getId).collect(Collectors.toSet()));
    }

    public List<SIVersion> findBySIs(Set<String> siIds) {
        return siIds.stream()
                .flatMap(siId -> findBySIId(siId).stream())
                .collect(Collectors.toList());
    }

    public List<SIVersion> findBySIId(String id) {
        return query(id, "id = :hashKeyValue");
    }
}
