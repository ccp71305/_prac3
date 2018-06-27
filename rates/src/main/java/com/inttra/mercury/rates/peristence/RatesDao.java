package com.inttra.mercury.rates.peristence;


import com.amazonaws.services.dynamodbv2.datamodeling.*;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.rates.model.Rate;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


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

    //TODO implement security whether logged in user company has rights to view this rate
    public Optional<Rate> findOne(String rateId){
        Rate rate = dynamoDBMapper.load(Rate.class,rateId);
        Optional<Rate> optionalRate = Optional.ofNullable(rate);
        return optionalRate;
    }

    //TODO implement security return only rates that the user has rights to view
    //also revisit table scanning and change it to the query
    //with some smart key strategy

    public List<Rate> findManyByPortPair(String pol, String pod){

        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":pol", new AttributeValue().withS(pol));
        eav.put(":pod", new AttributeValue().withS(pod));

        DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                .withFilterExpression("portOfLoadUnloCode = :pol and portOfDischargeUnloCode = :pod").withExpressionAttributeValues(eav);

        List<Rate> result = dynamoDBMapper.scan(Rate.class,scanExpression);


        return result;

    }

}
