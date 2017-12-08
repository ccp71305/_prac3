package com.inttra.mercury.cam.supply.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;
import com.inttra.mercury.cam.supply.model.Supply;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Singleton
public class SupplyDao extends AbstractDynamoDBRepository<Supply, String> {

    @Inject
    public SupplyDao(final DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper.newTableMapper(Supply.class));
    }

    public SupplyDao(DynamoDBTableMapper<Supply, String, ?> mapper) {
        super(mapper);
    }

    public List<Supply> findSupplies(int globalParticipantId, YearAndWeek from, YearAndWeek to) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":participantId", new AttributeValue().withN(Integer.toString(globalParticipantId)));
        eav.put(":from", new AttributeValue().withN(from.toString()));
        eav.put(":to", new AttributeValue().withN(to.toString()));

        final DynamoDBQueryExpression<Supply> queryExpression = new DynamoDBQueryExpression<Supply>()
                .withIndexName("globalParticipantId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("globalParticipantId = :participantId and yearAndWeek between :from and :to")
                .withExpressionAttributeValues(eav);

        return query(queryExpression);
    }
}
