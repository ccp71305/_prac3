package com.inttra.mercury.cam.contract.service;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDeleteExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Contract;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

@Singleton
@Slf4j
public class ContractService {

    private DynamoDBMapper dynamoDBMapper;


    @Inject
    public ContractService(DynamoDBMapper dynamoDBMapper) {
        this.dynamoDBMapper = dynamoDBMapper;
    }

    public void saveContract(Contract contract, Integer globalParticipantId) {
        contract.setUniqueId(contract.constructPrimaryKey());
        contract.setGlobalParticipantId(globalParticipantId);
        dynamoDBMapper.save(contract);
    }

    public void deleteContract(Long contractNumber, Date effectiveFrom, Date effectiveUntil, Integer globalParticipantId) {
        Contract contract = Contract.builder()
                .contractNumber(contractNumber)
                .effectiveFrom(effectiveFrom)
                .effectiveUntil(effectiveUntil)
                .build();
        contract.setUniqueId(contract.constructPrimaryKey());

        Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withN(globalParticipantId.toString()));
        eav.put(":val2", new AttributeValue().withS(contract.getUniqueId()));

        DynamoDBDeleteExpression deleteExpression = new DynamoDBDeleteExpression()
                .withConditionExpression("globalParticipantId = :val1 and uniqueId = :val2")
                .withExpressionAttributeValues(eav);

        // Note: Will throw exception if record does not exists
        dynamoDBMapper.delete(contract, deleteExpression);
    }

    public List<Contract> getAllContract(Integer globalParticipantId) {
        Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withN(globalParticipantId.toString()));

        DynamoDBQueryExpression<Contract> queryExpression = new DynamoDBQueryExpression<Contract>()
                .withIndexName("globalParticipantIdIndex")
                .withConsistentRead(false)
                .withKeyConditionExpression("globalParticipantId = :val1")
                .withExpressionAttributeValues(eav);

        return dynamoDBMapper.query(Contract.class, queryExpression);
    }

}
