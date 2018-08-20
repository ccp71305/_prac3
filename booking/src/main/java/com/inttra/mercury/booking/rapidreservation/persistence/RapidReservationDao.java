package com.inttra.mercury.booking.rapidreservation.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservationConfiguration;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RapidReservationDao extends DynamoDBCrudRepository<RapidReservationConfiguration, DynamoHashAndSortKey<String, String>> {

    @Inject
    public RapidReservationDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig,
            DynamoRepositoryConfig.builder().domainType(RapidReservationConfiguration.class)
                .build());
    }

    public List<RapidReservationConfiguration> findByCarrierId(String carrierId) {
        List<RapidReservationConfiguration> resultList = this.query(carrierId, "carrierId = :hashKeyValue");
        return resultList != null ? resultList : Collections.emptyList();
    }

    public Optional<RapidReservationConfiguration> findByCarrierIdConditionId(String carrierId, String conditionId) {
        return this.findOne(RapidReservationConfiguration.builder()
            .carrierId(carrierId).conditionId(conditionId).build());
    }
}
