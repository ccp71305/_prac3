package com.inttra.mercury.sifeed.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.common.vo.SI;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class SIDao extends DynamoDBCrudRepository<SI, DynamoHashAndSortKey<String, String>> {
    @Inject
    public SIDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(SI.class)
                        .build()
        );
    }

    public List<SI> findByInttraReferenceNumber(String inttraReferenceNumber) {
        List<SI> details = query(SI.INTTRA_REFERENCE_NUMBER_INDEX, inttraReferenceNumber,
                null, "siInttraReferenceNumber = :hashKeyValue");
        return findBySIs(details.stream().map(SI::getId).collect(Collectors.toSet()));
    }

    public List<SI> findBySIs(Set<String> bookingIds) {
        return bookingIds.stream()
                .flatMap(bookingId -> findBySIId(bookingId).stream())
                .collect(Collectors.toList());
    }

    public List<SI> findBySIId(String id) {
        return query(id, "id = :hashKeyValue");
    }
}
