package com.inttra.mercury.cam.contract.service;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.exceptions.AccountIsNotFoundException;
import com.inttra.mercury.cam.contract.exceptions.CannotEditContractException;
import com.inttra.mercury.cam.contract.exceptions.ContractAlreadyExistsException;
import com.inttra.mercury.cam.contract.exceptions.ContractAssociationExistsException;
import com.inttra.mercury.cam.contract.model.Account;
import com.inttra.mercury.cam.contract.model.AllocationBooking;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.MqcType;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerByKeysLoader;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.supply.model.SupplyBooking;
import org.assertj.core.api.ThrowableAssert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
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
    public static final TenantContext TENANT_CONTEXT = TenantContext.builder()
            .globalParticipantId(GLOBAL_PARTICIPANT_ID)
            .build();
    private static final int EXISTING_INTTRA_COMPANY_ID = 56789;
    private static final int NON_EXISTING_INTTRA_COMPANY_ID = 10000;
    private static final Integer CARRIER_ID = 444;
    private static final String CUSTOMER_ID = "123";
    private static final String CUSTOMER_NAME = "Customer Name";
    public static final LocalDateTime DATE_TIME = LocalDateTime.of(2018, 3, 15, 15, 35, 0);

    @Mock
    private ContractDao contractDao;

    @Mock
    private User user;

    @Mock
    private AuditFactory auditService;

    @Mock
    private NetworkParticipantServiceClient npClient;

    @Mock
    private CustomerService customerService;

    @Mock
    private ContractTrackerService contractTrackerService;

    @Mock
    private CustomerByKeysLoader customerByKeysLoader;

    @InjectMocks
    private ContractService contractService;

    @Before
    public void setUp() throws Exception {
        given(npClient.getGlobalParticipantId(eq(NON_EXISTING_INTTRA_COMPANY_ID)))
                .willThrow(new NetworkParticipantNotFoundException(NON_EXISTING_INTTRA_COMPANY_ID));
        given(npClient.getGlobalParticipantId(eq(EXISTING_INTTRA_COMPANY_ID)))
                .willReturn(GLOBAL_PARTICIPANT_ID);
        given(npClient.verifyConnectionBetweenParticipants(eq(GLOBAL_PARTICIPANT_ID), eq("carrier"), anyList()))
                .willReturn(ImmutableMap.of(CARRIER_ID, true));

        given(npClient.getNetworkParticipantById(eq(CARRIER_ID)))
                .willReturn(Optional.of(new NetworkParticipant()));

        given(customerByKeysLoader.getByKeys(eq(Collections.singletonList(CUSTOMER_ID))))
                .willReturn(Collections.singletonList(Customer.builder().customerKey(CUSTOMER_ID).name(CUSTOMER_NAME).build()));
    }

    @Test
    public void saveContract_shouldThrowException_whenNPClientNotFound() {
        // when / then
        assertThatThrownBy(() -> contractService.saveContract(TENANT_CONTEXT, null))
                .isExactlyInstanceOf(NullPointerException.class);
        verifyZeroInteractions(contractDao);
    }

    @Test
    public void saveContract_shouldThrowException_whenContractAlreadyExists() {
        // given
        final Contract contractToSave = Contract.builder()
                .contractNumber(CONTRACT_NUMBER)
                .carrierParticipantId(CARRIER_ID)
                .commitments(ImmutableList.of())
                .build();
        final String expectedUniqueId = Contract.builder()
                .contractNumber(CONTRACT_NUMBER)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .build()
                .constructPrimaryKey();
        given(contractDao.findOne(expectedUniqueId)).willReturn(Optional.of(new Contract()));

        // when / the
        assertThatThrownBy(() -> contractService.saveContract(TENANT_CONTEXT, contractToSave))
                .isExactlyInstanceOf(ContractAlreadyExistsException.class)
                .hasMessageStartingWith(ContractAlreadyExistsException.MESSAGE);
        verify(contractDao, only()).findOne(expectedUniqueId);
    }

    @Test
    public void saveContract_shouldThrowException_whenCustomerNotFound() {
        //given
        final Commitment commitmentToSave = Commitment.builder()
                .rateType(RateType.NAC)
                .mqcsInTEUs(12)
                .accounts(Collections.singletonList(Account.builder().key("8282").build()))
                .build();
        final Contract contractToSave = Contract.builder()
                .contractNumber(CONTRACT_NUMBER)
                .carrierParticipantId(CARRIER_ID)
                .mqcType(MqcType.CONTRACT)
                .commitments(Collections.singletonList(commitmentToSave))
                .build();

        //when
        ThrowableAssert.ThrowingCallable saveContract = () -> contractService.saveContract(TENANT_CONTEXT, contractToSave);

        //then
        assertThatThrownBy(saveContract).isExactlyInstanceOf(AccountIsNotFoundException.class);
    }

    @Test
    public void saveContract_shouldEnrichTermMQCContract() throws Exception {
        // given
        final Commitment commitmentToSave = Commitment.builder()
                .rateType(RateType.NAC)
                .mqcsInTEUs(12)
                .accounts(Collections.singletonList(Account.builder().key(CUSTOMER_ID).build()))
                .build();
        final Contract contractToSave = Contract.builder()
                .contractNumber(CONTRACT_NUMBER)
                .carrierParticipantId(CARRIER_ID)
                .mqcType(MqcType.TERM)
                .commitments(Collections.singletonList(commitmentToSave))
                .build();
        final Commitment expectedCommitment = Commitment.builder()
                .rateType(RateType.NAC)
                .mqcsInTEUs(12)
                .accounts(Collections.singletonList(Account.builder().key(CUSTOMER_ID).name(CUSTOMER_NAME).build()))
                .build();
        final Contract expectedContract = Contract.builder()
                .carrierParticipantId(CARRIER_ID)
                .contractNumber(CONTRACT_NUMBER)
                .mqcType(MqcType.TERM)
                .contractLevelMqcs(12)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .commitments(Collections.singletonList(expectedCommitment))
                .build();
        final String expectedUniqueId = expectedContract.constructPrimaryKey();
        expectedContract.setUniqueId(expectedUniqueId);
        given(contractDao.findOne(expectedUniqueId)).willReturn(Optional.empty());
        given(contractDao.save(any())).will(returnFirstArgument());
        verifyNoMoreInteractions(contractDao);

        // when
        final Contract contract = contractService.saveContract(TENANT_CONTEXT, contractToSave);

        // then
        assertThat(contract).isEqualTo(expectedContract);
        verify(contractDao).findOne(expectedUniqueId);
        verify(contractDao).save(expectedContract);
    }

    @Test
    public void saveContract_setUpMqc() throws Exception {
        // given
        Contract contractToSave = createTestContract();
        contractToSave.setMqcType(MqcType.TERM);
        contractToSave.setContractLevelMqcs(214);
        contractToSave.getCommitments().add(Commitment.builder().rateType(RateType.FAK).mqcsInTEUs(25).build());
        contractToSave.getCommitments().add(Commitment.builder().rateType(RateType.FAK).mqcsInTEUs(10).build());
        given(contractDao.findOne(contractToSave.getUniqueId())).willReturn(Optional.empty());
        given(contractDao.save(any())).will(returnFirstArgument());

        //when
        Contract actualContract = contractService.saveContract(TENANT_CONTEXT, contractToSave);

        //then
        assertThat(actualContract).isNotNull();
        assertThat(actualContract.getContractLevelMqcs()).isEqualTo(35);
    }

    @Test
    public void saveContract_itSetsAuditInfoToNull() throws Exception {
        // given
        final Contract contractToSave = createTestContract();
        contractToSave.setAudit(Audit.builder().createdBy("Jeffrey Getzin").build());

        given(contractDao.findOne(contractToSave.getUniqueId())).willReturn(Optional.empty());
        given(contractDao.save(any())).will(returnFirstArgument());
        given(user.getCompanyId()).willReturn(EXISTING_INTTRA_COMPANY_ID);
        given(auditService.create(any(), eq(contractToSave)))
                .willReturn(new Audit("creator", DATE_TIME, "updator", DATE_TIME));

        //when
        final Contract actualContract = contractService.saveContract(TENANT_CONTEXT, contractToSave);

        //then
        assertThat(actualContract).isNotNull();
        assertThat(actualContract.getAudit()).isNull();
    }

    @Test
    public void updateContract_setUpMqc() throws Exception {
        // given
        Contract contractFromDb = createTestContract();
        Contract contractToUpdate = createTestContract();
        contractToUpdate.setMqcType(MqcType.CONTRACT);
        contractToUpdate.setContractLevelMqcs(214);
        contractToUpdate.getCommitments().add(Commitment.builder().rateType(RateType.FAK).mqcsInTEUs(25).build());
        given(contractDao.findOne(contractToUpdate.getUniqueId())).willReturn(Optional.of(contractFromDb));
        given(contractDao.save(any())).will(returnFirstArgument());

        //when
        Contract actualContract = contractService.updateContract(TENANT_CONTEXT, contractToUpdate);

        //then
        assertThat(actualContract).isNotNull();
        assertThat(actualContract.getCommitments()).allMatch(commitment -> commitment.getMqcsInTEUs() == null);
    }

    @Test
    public void updateContract_shouldNotOverrideBookings() throws Exception {
        //given
        Contract contractFromDb = createTestContract();
        final AllocationBooking booking = AllocationBooking.builder().allocationId("54").bookedTeu(123).build();
        contractFromDb.setBookings(Collections.singletonList(booking));
        final SupplyBooking supplyBooking = SupplyBooking.builder().bookedTeu(582).supplyId("112").build();
        contractFromDb.setSupplyBookings(Collections.singletonList(supplyBooking));

        Contract contractToUpdate = createTestContract();

        given(contractDao.findOne(contractToUpdate.getUniqueId())).willReturn(Optional.of(contractFromDb));
        given(contractDao.save(any())).will(returnFirstArgument());
        given(auditService.create(any(), eq(contractFromDb)))
                .willReturn(new Audit("creator", DATE_TIME, "updator", DATE_TIME));

        //when
        Contract actualContract = contractService.updateContract(TENANT_CONTEXT, contractToUpdate);

        //then
        assertThat(actualContract).isNotNull();
        assertThat(actualContract.getBookings()).containsExactly(booking);
        assertThat(actualContract.getSupplyBookings()).containsExactly(supplyBooking);
    }

    @Test
    public void updateContract_shouldThrowException_whenContractNotFound() {
        // given
        final Contract contract = createTestContract();
        given(contractDao.findOne(contract.getUniqueId())).willReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> contractService.updateContract(TENANT_CONTEXT, contract))
                .isExactlyInstanceOf(CannotEditContractException.class)
                .hasMessage("Cannot find contract with id:" + contract.getUniqueId());
        verify(contractDao, only()).findOne(eq(contract.getUniqueId()));
    }

    @Test
    public void updateContract_shouldThrowException_whenContractModifiedSimultaneously() {
        // given
        final Contract contractFromDB = createTestContract();
        final Contract contractToUpdate = createTestContract();
        given(contractDao.findOne(contractToUpdate.getUniqueId())).willReturn(Optional.of(contractFromDB));
        final String exceptionMessage = "Opt lock";
        given(contractDao.save(any())).willThrow(new ConditionalCheckFailedException(exceptionMessage));
        given(auditService.create(any(), eq(contractFromDB)))
                .willReturn(Audit.builder().createdBy("test").createdDateUtc(DATE_TIME).build());

        // when / then
        assertThatThrownBy(() -> contractService.updateContract(TENANT_CONTEXT, contractToUpdate))
                .isExactlyInstanceOf(StaleDataException.class)
                .hasMessageStartingWith("Contract has been modified in the meantime.");
        verify(contractDao).findOne(eq(contractToUpdate.getUniqueId()));
        verify(contractDao).save(eq(contractToUpdate));
    }

    @Test
    public void updateContract_shouldUpdateContract() throws Exception {
        // given
        final Contract contractFromDB = createTestContract();
        final Contract contractToUpdate = createTestContract();
        given(contractDao.findOne(contractToUpdate.getUniqueId())).willReturn(Optional.of(contractFromDB));
        given(contractDao.save(any())).will(returnFirstArgument());
        given(auditService.create(any(), eq(contractFromDB)))
                .willReturn(new Audit("creator", DATE_TIME, "updator", DATE_TIME));

        // when
        final Contract updatedContract = contractService.updateContract(TENANT_CONTEXT, contractToUpdate);

        // then
        assertThat(updatedContract).isNotNull();
        assertThat(updatedContract.getAudit()).isNotNull();
        assertThat(updatedContract.getAudit().getCreatedBy()).isEqualTo("creator");
        assertThat(updatedContract.getAudit().getLastModifiedBy()).isEqualTo("updator");
        verify(contractDao).findOne(contractToUpdate.getUniqueId());
        verify(contractDao).save(eq(updatedContract));
        verifyNoMoreInteractions(contractDao);
    }

    @Test
    public void deleteContract_shouldThrowException_whenNPClientNotFound() throws NetworkParticipantNotFoundException {
        // when / then
        assertThatThrownBy(() -> contractService.deleteContract(null, null, null, NON_EXISTING_INTTRA_COMPANY_ID))
                .isExactlyInstanceOf(NetworkParticipantNotFoundException.class)
                .hasMessage(NetworkParticipantNotFoundException.MESSAGE + NON_EXISTING_INTTRA_COMPANY_ID);
        verifyZeroInteractions(contractDao);
    }

    @Test
    public void deleteContract_shouldDeleteContractWithProperId() throws NetworkParticipantNotFoundException, ContractAssociationExistsException {
        // given
        final String expectedId = getExpectedUniqueId();

        // when
        contractService.deleteContract(CONTRACT_NUMBER, EFFECTIVE_FROM, EFFECTIVE_UNTIL, EXISTING_INTTRA_COMPANY_ID);

        // then
        verify(contractDao, only()).delete(expectedId);
    }

    @Test
    public void getAllContracts_shouldFetchRepositoryByGlobalParticipantId() {
        // when
        contractService.getAllContracts(TENANT_CONTEXT, true);

        // then
        verify(contractDao).findByGlobalParticipantId(eq(GLOBAL_PARTICIPANT_ID));
    }

    @Test
    public void getContractById_shouldReturnNull_whenNPClientNotFound() {
        // when
        final Optional<Contract> result = contractService.getContractById(
                CONTRACT_NUMBER,
                EFFECTIVE_FROM,
                EFFECTIVE_UNTIL,
                NON_EXISTING_INTTRA_COMPANY_ID);

        // then
        assertThat(result).isNotPresent();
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

    private Contract createTestContract() {
        final Contract contract = Contract.builder()
                .contractNumber(CONTRACT_NUMBER)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .effectiveFrom(EFFECTIVE_FROM)
                .effectiveUntil(EFFECTIVE_UNTIL)
                .mqcType(MqcType.TERM)
                .carrierParticipantId(CARRIER_ID)
                .contractLevelMqcs(0)
                .commitments(new ArrayList<>())
                .audit(Audit.builder().createdBy("test").createdDateUtc(DATE_TIME).build())
                .build();
        contract.setUniqueId(contract.constructPrimaryKey());
        return contract;
    }

    private String getExpectedUniqueId() {
        return createTestContract().getUniqueId();
    }

    private Answer<Object> returnFirstArgument() {
        return i -> i.getArgument(0);
    }
}
