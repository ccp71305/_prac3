package com.inttra.mercury.cam.contract.service;

import com.inttra.mercury.cam.contract.exceptions.ContractAlreadyExistsException;
import com.inttra.mercury.cam.contract.exceptions.NetworkParticipantNotFound;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.model.NetworkParticipant;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.contract.service.external.NetworkParticipantServiceClient;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class ContractServiceTest {

    private static final String CONTRACT_NUMBER = "constract-number-#2";
    private static final LocalDate EFFECTIVE_FROM = LocalDate.of(2000, 1, 1);
    private static final LocalDate EFFECTIVE_UNTIL = LocalDate.of(2001, 2, 2);
    private static final int GLOBAL_PARTICIPANT_ID = 124;
    private static final int EXISTING_INTTRA_COMPANY_ID = 56789;
    private static final int NON_EXISTING_INTTRA_COMPANY_ID = 10000;

    @Mock
    private ContractDao contractDao;

    @Mock
    private NetworkParticipantServiceClient npClient;

    @InjectMocks
    private ContractService contractService;

    @Before
    public void setUp() throws Exception {
        given(npClient.getNetworkParticipantByInttraCompanyId(eq(NON_EXISTING_INTTRA_COMPANY_ID)))
                .willReturn(Optional.empty());
        final NetworkParticipant networkParticipant = createParticipant(GLOBAL_PARTICIPANT_ID, null);
        given(npClient.getNetworkParticipantByInttraCompanyId(eq(EXISTING_INTTRA_COMPANY_ID)))
                .willReturn(Optional.of(networkParticipant));
    }

    @Test
    public void saveContract_shouldThrowException_whenNPClientNotFound() {
        // when / then
        assertThatThrownBy(() -> contractService.saveContract(null, NON_EXISTING_INTTRA_COMPANY_ID))
                .isExactlyInstanceOf(NetworkParticipantNotFound.class)
                .hasMessage(NetworkParticipantNotFound.MESSAGE + NON_EXISTING_INTTRA_COMPANY_ID);
        verifyZeroInteractions(contractDao);
    }

    @Test
    public void saveContract_shouldThrowException_whenContractAlreadyExists() {
        // given
        final Contract contractToSave = Contract.builder().contractNumber(CONTRACT_NUMBER).build();
        final String expectedUniqueId = Contract.builder()
                .contractNumber(CONTRACT_NUMBER)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .build()
                .constructPrimaryKey();
        given(contractDao.findOne(expectedUniqueId)).willReturn(new Contract());

        // when / the
        assertThatThrownBy(() -> contractService.saveContract(contractToSave, EXISTING_INTTRA_COMPANY_ID))
                .isExactlyInstanceOf(ContractAlreadyExistsException.class)
                .hasMessageStartingWith(ContractAlreadyExistsException.MESSAGE);
        verify(contractDao, only()).findOne(expectedUniqueId);
    }

    @Test
    public void saveContract_shouldEnrichContractWithSomeData() throws Exception {
        // given
        final Contract contractToSave = Contract.builder().contractNumber(CONTRACT_NUMBER).build();
        final Contract expectedContract = Contract.builder()
                .contractNumber(CONTRACT_NUMBER)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .build();
        final String expectedUniqueId = expectedContract.constructPrimaryKey();
        expectedContract.setUniqueId(expectedUniqueId);
        given(contractDao.findOne(expectedUniqueId)).willReturn(null);
        given(contractDao.save(any())).will(returnFirstArgument());
        verifyNoMoreInteractions(contractDao);

        // when
        final Contract contract = contractService.saveContract(contractToSave, EXISTING_INTTRA_COMPANY_ID);

        // then
        assertThat(contract).isEqualTo(expectedContract);
        verify(contractDao).findOne(expectedUniqueId);
        verify(contractDao).save(expectedContract);
    }

    @Test
    public void deleteContract_shouldThrowException_whenNPClientNotFound() throws NetworkParticipantNotFound {
        // when / then
        assertThatThrownBy(() -> contractService.deleteContract(null, null, null, NON_EXISTING_INTTRA_COMPANY_ID))
                .isExactlyInstanceOf(NetworkParticipantNotFound.class)
                .hasMessage(NetworkParticipantNotFound.MESSAGE + NON_EXISTING_INTTRA_COMPANY_ID);
        verifyZeroInteractions(contractDao);
    }

    @Test
    public void deleteContract_shouldDeleteContractWithProperId() throws NetworkParticipantNotFound {
        // given
        final String expectedId = getExpectedUniqueId();

        // when
        contractService.deleteContract(CONTRACT_NUMBER, EFFECTIVE_FROM, EFFECTIVE_UNTIL, EXISTING_INTTRA_COMPANY_ID);

        // then
        verify(contractDao, only()).delete(expectedId);
    }

    @Test
    public void getAllContracts_shouldReturnEmptyList_whenNPClientNotFound() {
        // when
        final List<Contract> result = contractService.getAllContracts(NON_EXISTING_INTTRA_COMPANY_ID);

        // then
        verifyZeroInteractions(contractDao);
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    public void getAllContracts_shouldFetchRepositoryByGlobalParticipantId() {
        // when
        contractService.getAllContracts(EXISTING_INTTRA_COMPANY_ID);

        // then
        verify(contractDao).findByGlobalParticipantId(eq(GLOBAL_PARTICIPANT_ID));
    }

    @Test
    public void getContractById_shouldReturnNull_whenNPClientNotFound() {
        // when
        final Contract result = contractService.getContractById(
                CONTRACT_NUMBER,
                EFFECTIVE_FROM,
                EFFECTIVE_UNTIL,
                NON_EXISTING_INTTRA_COMPANY_ID);

        // then
        assertThat(result).isNull();
        verifyZeroInteractions(contractDao);
    }

    @Test
    public void getContractById_shouldQueryDaoWithProperId() {
        // given
        final String expectedId = getExpectedUniqueId();

        // when
        contractService.getContractById(CONTRACT_NUMBER, EFFECTIVE_FROM, EFFECTIVE_UNTIL, EXISTING_INTTRA_COMPANY_ID);

        // then
        verify(contractDao, only()).findOne(expectedId);
    }

    private NetworkParticipant createParticipant(final int id, final Integer globalParentId) {
        return new NetworkParticipant(id, "name", "companyId", globalParentId);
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