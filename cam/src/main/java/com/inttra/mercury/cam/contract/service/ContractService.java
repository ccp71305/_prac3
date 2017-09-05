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

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class ContractService {

    private final DynamoDBMapper dynamoDBMapper;

    @Inject
    public ContractService(DynamoDBMapper dynamoDBMapper) {
        this.dynamoDBMapper = dynamoDBMapper;
    }

    public Contract saveContract(Contract contract, int globalParticipantId) {
        contract.setGlobalParticipantId(globalParticipantId);
        contract.setUniqueId(contract.constructPrimaryKey());
        dynamoDBMapper.save(contract);
        return contract;
    }

    public void deleteContract(String contractNumber, LocalDate effectiveFrom, LocalDate effectiveUntil, int globalParticipantId) {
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
                .withIndexName("globalParticipantId-index")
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

    public Contract getContractById(String contractNumber, LocalDate effectiveFrom, LocalDate effectiveUntil, int globalParticipantId) {

        Contract contract = Contract.builder()
                .contractNumber(contractNumber)
                .effectiveFrom(effectiveFrom)
                .effectiveUntil(effectiveUntil)
                .globalParticipantId(globalParticipantId)
                .build();

        contract.setUniqueId(contract.constructPrimaryKey());

        return dynamoDBMapper.load(contract);
    }

}
