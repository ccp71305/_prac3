package com.inttra.mercury.rates.infrastructure.repository;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.RateRepository;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Slf4j
@Singleton
public class RateDao implements RateRepository {
    private final DynamoDBMapper dynamoDBMapper;

    @Inject
    public RateDao(DynamoDBMapper dynamoDBMapper) {
        this.dynamoDBMapper = dynamoDBMapper;
    }

    @Override
    public CanonicalRate save(CanonicalRate rate) {
        dynamoDBMapper.save(rate);
        return rate;
    }

    @Override
    public List<CanonicalRate> saveAll(List<CanonicalRate> rates) {
        List<DynamoDBMapper.FailedBatch> failedBatches = dynamoDBMapper.batchSave(rates);

        if (!failedBatches.isEmpty()) {
            for (DynamoDBMapper.FailedBatch batch : failedBatches) {
                log.error("Failed to save rates: " + batch.getException());
                log.error("Unable to save " + batch.getUnprocessedItems());
            }
            throw new RuntimeException(failedBatches.toString());
        }
        return rates;
    }

    @Override
    public Optional<CanonicalRate> rateOfId(String rateId) {
        CanonicalRate rate = dynamoDBMapper.load(CanonicalRate.class, rateId);
        return Optional.ofNullable(rate);
    }

    @Override
    public List<CanonicalRate> ratesByPortPair(String pol, String pod) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":pol", new AttributeValue().withS(pol));
        eav.put(":pod", new AttributeValue().withS(pod));

        DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                .withFilterExpression("portOfLoadUnloCode = :pol and portOfDischargeUnloCode = :pod")
                .withExpressionAttributeValues(eav);

        return dynamoDBMapper.scan(CanonicalRate.class, scanExpression);
    }
}
