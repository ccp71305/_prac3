package com.inttra.mercury.cam.service;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.model.Contract;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class ContractService {

    private DynamoDBMapper dynamoDBMapper;

    @Inject
    public ContractService(DynamoDBMapper dynamoDBMapper) {
        this.dynamoDBMapper = dynamoDBMapper;
    }

    public Contract getContract(Long contractNumber) {
        return dynamoDBMapper.load(Contract.class, contractNumber);
    }

    public void saveContract(Contract contract) {
        dynamoDBMapper.save(contract);
    }

    public void deleteContract(Long contractNumber) {
        dynamoDBMapper.delete(Contract.builder().contractNumber(contractNumber).build());
    }
}
