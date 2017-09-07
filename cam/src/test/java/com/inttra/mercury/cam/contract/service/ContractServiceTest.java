package com.inttra.mercury.cam.contract.service;

import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ContractServiceTest {

    private static final String CONTRACT_NUMBER = "constract-number-#2";
    private static final LocalDate EFFECTIVE_FROM = LocalDate.of(2000, 1, 1);
    private static final LocalDate EFFECTIVE_UNTIL = LocalDate.of(2001, 2, 2);
    private static final int GLOBAL_PARTICIPANT_ID = 124;

    @Mock
    private ContractDao contractDao;

    @InjectMocks
    private ContractService contractService;

    @Test
    public void saveContract_shouldEnrichContractWithSomeData() {
        // given
        final Contract contractToSave = Contract.builder().contractNumber(CONTRACT_NUMBER).build();
        final Contract expectedContract = Contract.builder()
                .contractNumber(CONTRACT_NUMBER)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .build();
        expectedContract.setUniqueId(expectedContract.constructPrimaryKey());
        given(contractDao.save(any())).will(returnFirstArgument());

        // when
        final Contract contract = contractService.saveContract(contractToSave, GLOBAL_PARTICIPANT_ID);

        // then
        assertThat(contract).isEqualTo(expectedContract);
        verify(contractDao, only()).save(expectedContract);
    }

    @Test
    public void deleteContract_shouldDeleteContractWithProperId() {
        // given
        final String expectedId = getExpectedUniqueId();

        // when
        contractService.deleteContract(CONTRACT_NUMBER, EFFECTIVE_FROM, EFFECTIVE_UNTIL, GLOBAL_PARTICIPANT_ID);

        // then
        verify(contractDao, only()).delete(expectedId);
    }

    @Test
    public void getContractById_shouldQueryDaoWithProperId() {
        // given
        final String expectedId = getExpectedUniqueId();

        // when
        contractService.getContractById(CONTRACT_NUMBER, EFFECTIVE_FROM, EFFECTIVE_UNTIL, GLOBAL_PARTICIPANT_ID);

        // then
        verify(contractDao, only()).findOne(expectedId);
    }

    private String getExpectedUniqueId() {
        return String.format(
                "%d|%s|%d|%d",
                GLOBAL_PARTICIPANT_ID,
                CONTRACT_NUMBER,
                EFFECTIVE_FROM.toEpochDay(),
                EFFECTIVE_UNTIL.toEpochDay());
    }

    private Answer<Object> returnFirstArgument() {
        return i -> i.getArgument(0);
    }
}