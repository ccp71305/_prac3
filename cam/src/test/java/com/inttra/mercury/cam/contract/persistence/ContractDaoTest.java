package com.inttra.mercury.cam.contract.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.rules.LocalDynamoDBCreationRule;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

    @After
    public void tearDown() throws Exception {
        tableMapper.deleteTableIfExists();
    }

    private void createTable() {
        tableMapper.createTableIfNotExists(new ProvisionedThroughput(3L, 3L));
    }

    private void prepareData() {
        c1 = createContract(12, "#123");
        c2 = createContract(13, "#234");
        c3 = createContract(14, "#345");
        tableMapper.save(c1);
        tableMapper.save(c2);
        tableMapper.save(c3);
    }

    @Test
    public void shouldFindOnlyContractsFromGivenParticipant() {
        // when
        final List<Contract> all = contractDao.findByGlobalParticipantId(C2_GLOBAL_PARTICIPANT_ID);

        // then
        assertThat(all).isNotEmpty().hasSize(1).containsOnly(c2);
    }

    @Test
    public void shouldFindOnlyContractsWithGivenIds() {
        // when
        List<String> contracts = ImmutableList.of(
                c1.constructPrimaryKey(),
                c1.constructPrimaryKey(), // intentionally duplicated
                c3.constructPrimaryKey());
        final List<Contract> all = contractDao.findByIds(contracts);

        // then
        assertThat(all).isNotEmpty().hasSize(2).containsOnly(c1, c3);
    }


    @Test
    public void saveNewObject_shouldAssignInitialVersionValue() {
        // given
        final Contract contractToSave = createContract(15, "#999");

        // when
        contractDao.save(contractToSave);

        // then
        final Contract contractFromDB = tableMapper.load(contractToSave.getUniqueId());
        assertThat(contractFromDB.getVersion()).isEqualTo(1);
    }

    @Test
    public void updateObject_shouldThrowException_ifOptimisticLockViolated() {
        // given
        c1.setVersion(10);

        // when / then
        assertThatThrownBy(() -> contractDao.save(c1))
                .isExactlyInstanceOf(ConditionalCheckFailedException.class);
    }

    @Test
    public void updateObject_shouldBeSuccessful_andUpdateVersion() {

        // when / then
        final Contract savedContract = contractDao.save(c1);

        // then
        assertThat(savedContract).isNotNull();
        assertThat(savedContract.getVersion()).isEqualTo(2);
    }

    private Contract createContract(int globalParticipantId, String contractNumber) {
        ArrayList<Commitment> commitments = new ArrayList<>();
        commitments.add(Commitment.builder()
                .rateType(RateType.NAC)
                .mqcsInTEUs(1)
                .accountId(100)
                .accountName("accountName")
                .build());
        final Contract contract = Contract.builder()
                .globalParticipantId(globalParticipantId)
                .contractNumber(contractNumber)
                .carrierName("Carrier-" + contractNumber)
                .commitments(commitments)
                .build();
        contract.setUniqueId(contract.constructPrimaryKey());
        return contract;
    }

}