package com.inttra.mercury.rates.infrastructure.repository;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.rates.domain.model.Rate;
import com.inttra.mercury.rates.infrastructure.RateRepository;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Slf4j
public class RateDao extends DynamoDBCrudRepository<Rate, DynamoHashAndSortKey<String, String>> implements RateRepository {

    @Inject
    public RateDao(DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper,
                null,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(Rate.class)
                        .build()
        );
    }

    //TODO implement security return only rates that the user has rights to view
    //also revisit table scanning and change it to the query
    //with some smart key strategy

    @Override
    public Rate save(Rate rate) {
        return super.save(rate);
    }

    @Override
    public List<Rate> saveAll(List<Rate> rates) {
        return super.save(rates);
    }

    @Override
    public Optional<Rate> rateOfId(String rateId) {
        Rate rate = dynamoDBMapper.load(Rate.class,rateId);
        return Optional.ofNullable(rate);
    }

    @Override
    public List<Rate> ratesByPortPair(String pol, String pod) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":pol", new AttributeValue().withS(pol));
        eav.put(":pod", new AttributeValue().withS(pod));

        DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                .withFilterExpression("portOfLoadUnloCode = :pol and portOfDischargeUnloCode = :pod").withExpressionAttributeValues(eav);

        return dynamoDBMapper.scan(Rate.class,scanExpression);
    }
}
