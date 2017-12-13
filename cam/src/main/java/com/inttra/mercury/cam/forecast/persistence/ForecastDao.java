package com.inttra.mercury.cam.forecast.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;
import com.inttra.mercury.cam.forecast.model.Forecast;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ForecastDao extends AbstractDynamoDBRepository<Forecast, String> {

    @Inject
    public ForecastDao(final DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper.newTableMapper(Forecast.class));
    }

    public ForecastDao(DynamoDBTableMapper<Forecast, String, ?> mapper) {
        super(mapper);
    }

    public List<Forecast> findForecasts(int globalParticipantId, YearAndWeek from, YearAndWeek to) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":participantId", new AttributeValue().withN(Integer.toString(globalParticipantId)));
        eav.put(":from", new AttributeValue().withN(from.toString()));
        eav.put(":to", new AttributeValue().withN(to.toString()));

        final DynamoDBQueryExpression<Forecast> queryExpression = new DynamoDBQueryExpression<Forecast>()
                .withIndexName("globalParticipantId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("globalParticipantId = :participantId and yearAndWeek between :from and :to")
                .withExpressionAttributeValues(eav);

        return query(queryExpression);
    }

    public List<Forecast> findAllocatedForecasts(int globalParticipantId, YearAndWeek from, YearAndWeek to) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":allocatedKey", new AttributeValue().withS(Forecast.createIsAllocatedIndex(globalParticipantId, true)));
        eav.put(":from", new AttributeValue().withN(from.toString()));
        eav.put(":to", new AttributeValue().withN(to.toString()));

        final DynamoDBQueryExpression<Forecast> queryExpression = new DynamoDBQueryExpression<Forecast>()
                .withIndexName(Forecast.IS_ALLOCATED_INDEX)
                .withConsistentRead(false)
                .withKeyConditionExpression("allocatedKey = :allocatedKey and yearAndWeek between :from and :to")
                .withExpressionAttributeValues(eav);

        return query(queryExpression);
    }
}
