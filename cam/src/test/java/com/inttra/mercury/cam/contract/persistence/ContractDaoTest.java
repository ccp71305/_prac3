package com.inttra.mercury.cam.contract.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.rules.LocalDynamoDBCreationRule;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ContractDaoTest {

    @ClassRule
    public static final LocalDynamoDBCreationRule dynamoDB = new LocalDynamoDBCreationRule();

    private static final int C2_GLOBAL_PARTICIPANT_ID = 13;

    private DynamoDBMapper mapper = new DynamoDBMapper(dynamoDB.getAmazonDynamoDB());
    private DynamoDBTableMapper<Contract, String, ?> tableMapper = mapper.newTableMapper(Contract.class);
    private ContractDao contractDao = new ContractDao(mapper);

    private Contract c1, c2, c3;

    @Before
    public void setUp() throws Exception {
        createTable();
        prepareData();
    }

    private void createTable() {
        tableMapper.createTableIfNotExists(new ProvisionedThroughput(3L, 3L));
    }

    private void prepareData() {
        c1 = createContract(12, "#123");
        c2 = createContract(13, "#234");
        c3 = createContract(14, "#345");
        tableMapper.batchSave(ImmutableList.of(c1, c2, c3));
    }

    @Test
    public void shouldFindOnlyContractsFromGivenParticipant() {
        // when
        final List<Contract> all = contractDao.findByGlobalParticipantId(C2_GLOBAL_PARTICIPANT_ID);

        // then
        assertThat(all).isNotEmpty().hasSize(1).containsOnly(c2);
    }

    private Contract createContract(int globalParticipantId, String contractNumber) {
        final Contract contract = Contract.builder()
                .globalParticipantId(globalParticipantId)
                .contractNumber(contractNumber)
                .carrierName("Carrier-" + contractNumber)
                .build();
        contract.setUniqueId(contract.constructPrimaryKey());
        return contract;
    }

}