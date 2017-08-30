package com.inttra.mercury.cam.contract.service;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDeleteExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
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

    public void saveContract(Contract contract, Integer companyId) {
        contract.setPrimaryKey(contract.constructPrimaryKey());
        contract.setCompanyId(companyId);
        dynamoDBMapper.save(contract);
    }

    public void deleteContract(Long contractNumber, Date effectiveFrom, Date effectiveUntil, Integer companyId) {
        Contract contract = Contract.builder()
                .contractNumber(contractNumber)
                .effectiveFrom(effectiveFrom)
                .effectiveUntil(effectiveUntil)
                .build();
        contract.setPrimaryKey(contract.constructPrimaryKey());

        Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withN(companyId.toString()));
        eav.put(":val2", new AttributeValue().withS(contract.getPrimaryKey()));

        DynamoDBDeleteExpression deleteExpression = new DynamoDBDeleteExpression()
                .withConditionExpression("companyId = :val1 and primaryKey = :val2")
                .withExpressionAttributeValues(eav);

        // Note: Will throw exception if record does not exists
        dynamoDBMapper.delete(contract, deleteExpression);
    }

    public List<Contract> getAllContract(Integer companyId) {
        Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withN(companyId.toString()));

        DynamoDBQueryExpression<Contract> queryExpression = new DynamoDBQueryExpression<Contract>()
                .withIndexName("companyIdIndex")
                .withConsistentRead(false)
                .withKeyConditionExpression("companyId = :val1")
                .withExpressionAttributeValues(eav);

        return dynamoDBMapper.query(Contract.class, queryExpression);
    }

    public Optional<Contract> getContract(Long contractNumber, Date effectiveFrom, Date effectiveUntil, Integer companyId) {
        String primaryKey = Contract.builder()
                .contractNumber(contractNumber)
                .effectiveFrom(effectiveFrom)
                .effectiveUntil(effectiveUntil)
                .build().constructPrimaryKey();
        Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withN(companyId.toString()));
        eav.put(":val2", new AttributeValue().withS(primaryKey));

        DynamoDBQueryExpression<Contract> queryExpression = new DynamoDBQueryExpression<Contract>()
                .withIndexName("companyIdIndex")
                .withConsistentRead(false)
                .withKeyConditionExpression("companyId = :val1 and primaryKey = :val2")
                .withExpressionAttributeValues(eav);

        List<Contract> result = dynamoDBMapper.query(Contract.class, queryExpression);
        if (result.isEmpty()) {
            return Optional.empty();
        } else {
            return Optional.of(result.get(0));
        }
    }

}
