package com.inttra.mercury.cam.contract.upload;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractImportMapperService;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.service.external.CachingCompanyToParticipantResolver;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.contract.ContractExcelRow;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ContractImportMapperServiceTest {
    private static final String CARRIER_SCAC = "123";
    private static final int DEFAULT_AMOUNT_OF_ROWS = 5;
    private static final int GLOBAL_PARTICIPANT_ID = 123;
    private static final User USER = User.builder().companyId(GLOBAL_PARTICIPANT_ID).build();
    private static final int CARRIER_ID = 199;

    @Mock
    private CachingCompanyToParticipantResolver companyToParticipantResolver;

    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClient;

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private ContractImportMapperService contractImportMapperService;

    @Before
    public void setUp() throws Exception {
        given(companyToParticipantResolver.getGlobalParticipantId(any()))
                .willReturn(GLOBAL_PARTICIPANT_ID);

        given(networkParticipantServiceClient.findNetworkParticipantByScac(any()))
                .willReturn(Optional.of(NetworkParticipant.builder().name("Carrier " + CARRIER_SCAC).id(CARRIER_ID).build()));

        given(customerService.getByAlias(any(), any()))
                .willAnswer(invocation -> Optional.of(Customer.builder().customerKey("Key " + invocation.getArgument(1)).build()));
    }

    @Test
    public void shouldSuccessfullyMapValidContracts() {
        //given
        List<ProcessedRecord<ContractExcelRow>> contractExcelRows = IntStream.rangeClosed(1, DEFAULT_AMOUNT_OF_ROWS)
                .mapToObj(i -> new ProcessedRecord<>(i, createValidContractExcelRow(Integer.toString(i)), Arrays.asList()))
                .collect(toList());

        //when
        List<ProcessedRecord<Contract>> contracts = contractImportMapperService.map(USER, contractExcelRows);

        //then
        assertThat(contracts.size()).isEqualTo(DEFAULT_AMOUNT_OF_ROWS);
        contracts.stream().forEach(record -> assertThat(record.getErrors()).isEmpty());
    }

    @Test
    public void shouldDetectInvalidContracts() {
        //given
        List<ProcessedRecord<ContractExcelRow>> contractExcelRows = IntStream.rangeClosed(1, DEFAULT_AMOUNT_OF_ROWS)
                .mapToObj(i -> new ProcessedRecord<>(i, createValidContractExcelRow(Integer.toString(i)), Arrays.asList()))
                .collect(toList());
        contractExcelRows.get(0).getBean().setEffectiveFrom(LocalDate.of(2018, 1, 1));
        contractExcelRows.get(0).getBean().setEffectiveUntil(LocalDate.of(2017, 1, 1));

        //when
        List<ProcessedRecord<Contract>> contracts = contractImportMapperService.map(USER, contractExcelRows);

        //then
        assertThat(contracts.size()).isEqualTo(DEFAULT_AMOUNT_OF_ROWS);

        List<String> errors = contracts.get(0).getErrors();
        assertThat(errors.size()).isEqualTo(1);
        assertThat(errors.get(0)).isEqualTo("effectiveUntilValid: Incorrect effectiveUntil date. Should be in (effectiveFrom, +3 years) range.");

        contracts.stream().skip(1).forEach(record -> assertThat(record.getErrors()).isEmpty());
    }

    @Test
    public void shouldDetectDuplicateContracts() {
        //given
        List<ProcessedRecord<ContractExcelRow>> contractExcelRows = IntStream.rangeClosed(1, DEFAULT_AMOUNT_OF_ROWS)
                .mapToObj(i -> new ProcessedRecord<>(i, createValidContractExcelRow(Integer.toString(i)), Arrays.asList()))
                .collect(toList());
        contractExcelRows.add(new ProcessedRecord<>(
                DEFAULT_AMOUNT_OF_ROWS + 1,
                createValidContractExcelRow(Integer.toString(DEFAULT_AMOUNT_OF_ROWS)),
                Arrays.asList()));

        //when
        List<ProcessedRecord<Contract>> contracts = contractImportMapperService.map(USER, contractExcelRows);

        //then
        assertThat(contracts.size()).isEqualTo(DEFAULT_AMOUNT_OF_ROWS + 1);

        List<String> errors = contracts.get(DEFAULT_AMOUNT_OF_ROWS - 1).getErrors();
        assertThat(errors.size()).isEqualTo(1);
        assertThat(errors.get(0)).isEqualTo(String.format("Duplicate contracts found on rows %s.", DEFAULT_AMOUNT_OF_ROWS + 1));
    }

    @Test
    public void shouldCorrectlyMapContractExcelRowToContract() {
        //given
        List<ProcessedRecord<ContractExcelRow>> contractExcelRows = IntStream.rangeClosed(1, DEFAULT_AMOUNT_OF_ROWS)
                .mapToObj(i -> new ProcessedRecord<>(i, createValidContractExcelRow(Integer.toString(i)), Arrays.asList()))
                .collect(toList());

        //when
        List<ProcessedRecord<Contract>> contracts = contractImportMapperService.map(USER, contractExcelRows);

        //then
        Contract[] expectedContracts = contractExcelRows.stream()
                .map(ProcessedRecord::getBean)
                .map(this::createContractFrom)
                .toArray(Contract[]::new);
        assertThat(contracts.stream().map(ProcessedRecord::getBean).collect(toList())).containsExactly(expectedContracts);
    }

    private ContractExcelRow createValidContractExcelRow(String contractNumber) {
        return ContractExcelRow.builder()
                .carrierScac(CARRIER_SCAC)
                .comment("No comment")
                .contractId(contractNumber)
                .effectiveFrom(LocalDate.of(2018, 1, 1))
                .effectiveUntil(LocalDate.of(2019, 1, 1))
                .commitments(Arrays.asList(new ContractExcelRow.Commitment(RateType.FAK, 2, "")))
                .build();
    }

    private Contract createContractFrom(ContractExcelRow contractExcelRow) {
        Contract contract = Contract.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .carrierName("Carrier " + CARRIER_SCAC)
                .contractNumber(contractExcelRow.getContractId())
                .carrierParticipantId(CARRIER_ID)
                .comments(contractExcelRow.getComment())
                .effectiveFrom(contractExcelRow.getEffectiveFrom())
                .effectiveUntil(contractExcelRow.getEffectiveUntil())
                .commitments(contractExcelRow.getCommitments().stream().map(this::createCommitmentFrom).collect(toList()))
                .build();
        contract.setUniqueId(contract.constructPrimaryKey());
        return contract;
    }

    private Commitment createCommitmentFrom(ContractExcelRow.Commitment commitmentRaw) {
        return Commitment.builder()
                .accountKey("Key " + commitmentRaw.getAccountAlias())
                .accountName(commitmentRaw.getAccountAlias())
                .mqcsInTEUs(commitmentRaw.getMqc())
                .rateType(commitmentRaw.getRateType())
                .build();
    }
}
