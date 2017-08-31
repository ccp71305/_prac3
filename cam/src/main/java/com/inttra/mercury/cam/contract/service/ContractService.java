package com.inttra.mercury.cam.contract.service;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDeleteExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Contract;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
                .globalParticipantId(globalParticipantId)
                .effectiveFrom(effectiveFrom)
                .effectiveUntil(effectiveUntil)
                .build();
        contract.setUniqueId(contract.constructPrimaryKey());

        Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val2", new AttributeValue().withS(contract.getUniqueId()));

        DynamoDBDeleteExpression deleteExpression = new DynamoDBDeleteExpression()
                .withConditionExpression("uniqueId = :val2")
                .withExpressionAttributeValues(eav);

        // Note: Will throw exception if record does not exists
        dynamoDBMapper.delete(contract, deleteExpression);
    }

    public List<Contract> getAllContract(Integer globalParticipantId) {
        Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withN(globalParticipantId.toString()));

        DynamoDBQueryExpression<Contract> queryExpression = new DynamoDBQueryExpression<Contract>()
                .withIndexName("globalParticipantId-carrerParticipantId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("globalParticipantId = :val1")
                .withExpressionAttributeValues(eav);

        PaginatedQueryList<Contract> pagedItems = dynamoDBMapper.query(Contract.class, queryExpression);
        List<Contract> itemIds = pagedItems.stream().collect(Collectors.toList());

        Map<String, List<Object>> contractMap =  dynamoDBMapper.batchLoad(itemIds);

        List<Contract> items = contractMap.values().stream()
                .flatMap(v -> v.stream())
                .map(o -> (Contract)o)
                .collect(Collectors.toList());

        return items;
    }

}
