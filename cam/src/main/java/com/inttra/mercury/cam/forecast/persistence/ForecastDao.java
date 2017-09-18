package com.inttra.mercury.cam.forecast.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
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

    public List<Forecast> findForecasts(int globalParticipantId, YearAndWeek yearAndWeek) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withN(Integer.toString(globalParticipantId)));
        eav.put(":val2", new AttributeValue().withN(yearAndWeek.toString()));

        final DynamoDBQueryExpression<Forecast> queryExpression = new DynamoDBQueryExpression<Forecast>()
                .withIndexName("globalParticipantId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("globalParticipantId = :val1 and yearAndWeek = :val2")
                .withExpressionAttributeValues(eav);

        final List<Forecast> itemsToGet = query(queryExpression);

        //TODO: move to upper class?
        return tableMapper.batchLoad(itemsToGet);
    }
}
