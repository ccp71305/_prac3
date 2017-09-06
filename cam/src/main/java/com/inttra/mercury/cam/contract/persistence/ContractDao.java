package com.inttra.mercury.cam.contract.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.repository.AbstractDynamoDBRepository;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Singleton
public class ContractDao extends AbstractDynamoDBRepository<Contract, String> {

    @Inject
    public ContractDao(final DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper.newTableMapper(Contract.class));
    }

    public List<Contract> findByGlobalParticipantId(final Integer globalParticipantId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withN(globalParticipantId.toString()));

        final DynamoDBQueryExpression<Contract> queryExpression = new DynamoDBQueryExpression<Contract>()
                .withIndexName("globalParticipantId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("globalParticipantId = :val1")
                .withExpressionAttributeValues(eav);

        final List<Contract> itemsToGet = query(queryExpression);
        
        // because global secondary index does not return all attributes it's required to fetch entries once again
        return tableMapper.batchLoad(itemsToGet);
    }
}
