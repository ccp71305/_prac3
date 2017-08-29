package com.inttra.mercury.cam.service;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.model.Contract;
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

    public Contract getContract(Long contractNumber, Date effectiveFrom, Date effectiveUntil, Integer userId) {
        // TODO: use user id as part of condition
        Contract contract = Contract.builder()
                .contractNumber(contractNumber)
                .effectiveFrom(effectiveFrom)
                .effectiveUntil(effectiveUntil)
                .build();
        return dynamoDBMapper.load(Contract.class, contract.constructPrimaryKey());
    }

    public void saveContract(Contract contract, Integer userId) {
        contract.setPrimaryKey(contract.constructPrimaryKey());
        contract.setUserId(userId);
        dynamoDBMapper.save(contract);
    }

    public void deleteContract(Long contractNumber, Date effectiveFrom, Date effectiveUntil) {
        // TODO: check if belong to that user
        Contract contract = Contract.builder()
                .contractNumber(contractNumber)
                .effectiveFrom(effectiveFrom)
                .effectiveUntil(effectiveUntil)
                .build();
        contract.setPrimaryKey(contract.constructPrimaryKey());
        dynamoDBMapper.delete(contract);
    }

    public List<Contract> getAllContract(Integer userId) {
        Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withN(userId.toString()));

        DynamoDBQueryExpression<Contract> queryExpression = new DynamoDBQueryExpression<Contract>()
                .withIndexName("userIdIndex")
                .withConsistentRead(false)
                .withKeyConditionExpression("userId = :val1")
                .withExpressionAttributeValues(eav);

        return dynamoDBMapper.query(Contract.class, queryExpression);
    }
}
