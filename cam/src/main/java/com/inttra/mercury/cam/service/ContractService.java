package com.inttra.mercury.cam.service;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.model.Contract;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;

@Singleton
@Slf4j
public class ContractService {

    private DynamoDBMapper dynamoDBMapper;

    @Inject
    public ContractService(DynamoDBMapper dynamoDBMapper) {
        this.dynamoDBMapper = dynamoDBMapper;
    }

    public Contract getContract(Long contractNumber, Date effectiveFrom, Date effectiveUntil) {
        Contract contract = Contract.builder()
                .contractNumber(contractNumber)
                .effectiveFrom(effectiveFrom)
                .effectiveUntil(effectiveUntil)
                .build();
        return dynamoDBMapper.load(Contract.class, contract.constructPrimaryKey());
    }

    public void saveContract(Contract contract) {
        contract.setPrimaryKey(contract.constructPrimaryKey());
        dynamoDBMapper.save(contract);
    }

    public void deleteContract(Long contractNumber, Date effectiveFrom, Date effectiveUntil) {
        Contract contract = Contract.builder()
                .contractNumber(contractNumber)
                .effectiveFrom(effectiveFrom)
                .effectiveUntil(effectiveUntil)
                .build();
        contract.setPrimaryKey(contract.constructPrimaryKey());
        dynamoDBMapper.delete(contract);
    }
}
