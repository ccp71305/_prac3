package com.inttra.mercury.rates.peristence;


import com.amazonaws.services.dynamodbv2.datamodeling.*;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.rates.model.Rate;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;


@Slf4j
public class RatesDao extends DynamoDBCrudRepository<Rate, DynamoHashAndSortKey<String, String>> {

    @Inject
    public RatesDao(DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper,
                null,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(Rate.class)
                        .build()
        );
    }



}
