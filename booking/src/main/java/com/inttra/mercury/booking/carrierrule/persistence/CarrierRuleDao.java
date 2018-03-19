package com.inttra.mercury.booking.carrierrule.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.carrierrule.model.CarrierRule;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;

@Slf4j
public class CarrierRuleDao extends DynamoDBCrudRepository<CarrierRule, DynamoHashAndSortKey<String, String>> {

    @Inject
    public CarrierRuleDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
            dynamoDBMapperConfig,
            DynamoRepositoryConfig
                .builder()
                .domainType(CarrierRule.class)
                .build()
        );
    }

    public List<CarrierRule> findByCarrierId(String carrierId) {
        return this.query(carrierId, null, "carrierId = :hashKeyValue");
    }

}
