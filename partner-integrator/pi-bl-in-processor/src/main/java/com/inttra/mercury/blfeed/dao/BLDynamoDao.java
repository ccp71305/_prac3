package com.inttra.mercury.blfeed.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.blfeed.model.BLVersion;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class BLDynamoDao extends DynamoDBCrudRepository<BLVersion, DynamoHashAndSortKey<String, String>> {

    @Inject
    public BLDynamoDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(BLVersion.class)
                        .build()
        );
    }

    public BLVersion load(String id, String rangeKey) {
        return dynamoDBMapper.load(BLVersion.class, id, rangeKey);
    }

    public List<BLVersion> findByInttraReferenceNumber(String inttraReferenceNumber) {
        List<BLVersion> details = query(BLVersion.INTTRA_REFERENCE_NUMBER_INDEX, inttraReferenceNumber,
                null, "blInttraReferenceNumber = :hashKeyValue");
        return findBySIs(details.stream().map(BLVersion::getId).collect(Collectors.toSet()));
    }

    public List<BLVersion> findBySIs(Set<String> bookingIds) {
        return bookingIds.stream()
                .flatMap(bookingId -> findBySIId(bookingId).stream())
                .collect(Collectors.toList());
    }

    public List<BLVersion> findBySIId(String id) {
        return query(id, "id = :hashKeyValue");
    }
}
