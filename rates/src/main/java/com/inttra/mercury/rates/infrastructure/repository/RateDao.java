package com.inttra.mercury.rates.infrastructure.repository;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.RateRepository;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Slf4j
public class RateDao extends DynamoDBCrudRepository<CanonicalRate, DynamoHashAndSortKey<String, String>> implements RateRepository {

    @Inject
    public RateDao(DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper,
                null,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(CanonicalRate.class)
                        .build()
        );
    }

    //TODO implement security return only rates that the user has rights to view
    //also revisit table scanning and change it to the query
    //with some smart key strategy

    @Override
    public CanonicalRate save(CanonicalRate rate) {
        return super.save(rate);
    }

    @Override
    public List<CanonicalRate> saveAll(List<CanonicalRate> rates) {
        return super.save(rates);
    }

    @Override
    public Optional<CanonicalRate> rateOfId(String rateId) {
        CanonicalRate rate = dynamoDBMapper.load(CanonicalRate.class,rateId);
        return Optional.ofNullable(rate);
    }

    @Override
    public List<CanonicalRate> ratesByPortPair(String pol, String pod) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":pol", new AttributeValue().withS(pol));
        eav.put(":pod", new AttributeValue().withS(pod));

        DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                .withFilterExpression("portOfLoadUnloCode = :pol and portOfDischargeUnloCode = :pod").withExpressionAttributeValues(eav);

        return dynamoDBMapper.scan(CanonicalRate.class,scanExpression);
    }
}
