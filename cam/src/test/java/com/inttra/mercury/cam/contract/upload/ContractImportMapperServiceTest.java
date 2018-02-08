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
import com.inttra.mercury.cam.forecast.validator.PartnershipValidator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ContractImportMapperServiceTest {
    private static final String CARRIER_SCAC1 = "123";
    private static final String CARRIER_SCAC2 = "124";
    private static final int CARRIER_ID1 = 199;
    private static final int CARRIER_ID2 = 152;
    private static final int DEFAULT_AMOUNT_OF_ROWS = 5;
    private static final int GLOBAL_PARTICIPANT_ID = 123;
    private static final User USER = User.builder().companyId(GLOBAL_PARTICIPANT_ID).build();
    private static final String ACCOUNT_NAME = "The Account";
    private static final String ACCOUNT_KEY = "Key";
    private static final LocalDate EFFECTIVE_FROM = LocalDate.of(2018, 1, 1);
    private static final LocalDate EFFECTIVE_UNTIL = LocalDate.of(2019, 1, 1);
    private static final String COMMENT = "No comment";
    private static final int MQC = 2;

    @Mock
    private CachingCompanyToParticipantResolver companyToParticipantResolver;

    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClient;

    @Mock
    private CustomerService customerService;

    @Mock
    private PartnershipValidator partnershipValidator;

    @InjectMocks
    private ContractImportMapperService contractImportMapperService;

    private final Map<String, Integer> carrierIdByScac = Stream.of(
            new AbstractMap.SimpleEntry<>(CARRIER_SCAC1, CARRIER_ID1),
            new AbstractMap.SimpleEntry<>(CARRIER_SCAC2, CARRIER_ID2))
            .collect(Collectors.toMap(AbstractMap.SimpleEntry::getKey, AbstractMap.SimpleEntry::getValue));

    private final Map<Integer, Boolean> validityByCarrierId = Stream.of(
            new AbstractMap.SimpleEntry<>(CARRIER_ID1, true),
            new AbstractMap.SimpleEntry<>(CARRIER_ID2, false))
            .collect(Collectors.toMap(AbstractMap.SimpleEntry::getKey, AbstractMap.SimpleEntry::getValue));

    @Before
    public void setUp() throws Exception {
        given(companyToParticipantResolver.getGlobalParticipantId(any()))
                .willReturn(GLOBAL_PARTICIPANT_ID);

        given(networkParticipantServiceClient.findNetworkParticipantByScac(any()))
                .willAnswer(invocationOnMock -> {
                    String scac = invocationOnMock.getArgument(0);
                    return Optional.of(NetworkParticipant.builder().scacCode(scac).name("Carrier " + scac).id(carrierIdByScac.get(scac)).build());
                });

        given(partnershipValidator.hasCarrierPartnership(any(), any()))
                .willAnswer(invocationOnMock -> {
                    Integer carrierId = invocationOnMock.getArgument(1);
                    return validityByCarrierId.get(carrierId);
                });

        given(customerService.getByAlias(any(), any()))
                .willReturn(Optional.of(Customer.builder().customerKey(ACCOUNT_KEY).name(ACCOUNT_NAME).build()));
    }

    @Test
    public void shouldSuccessfullyMapMultipleContracts() {
        //given
        List<ProcessedRecord<ContractExcelRow>> contractExcelRows = IntStream.rangeClosed(1, DEFAULT_AMOUNT_OF_ROWS)
                .mapToObj(i -> new ProcessedRecord<>(i, createValidContractExcelRow(Integer.toString(i)), Collections.emptyList()))
                .collect(toList());

        //when
        List<ProcessedRecord<Contract>> contracts = contractImportMapperService.map(USER, contractExcelRows);

        //then
        assertThat(contracts.size()).isEqualTo(DEFAULT_AMOUNT_OF_ROWS);
        contracts.forEach(record -> assertThat(record.getErrors()).isEmpty());
    }

    @Test
    public void shouldSuccessfullyMapContract() {
        //given
        final int rowIndex = 1;
        final String contractNumber = "Contract Number 1";
        ProcessedRecord<ContractExcelRow> contractExcelRow =
                new ProcessedRecord<>(rowIndex, createValidContractExcelRow(contractNumber), Collections.emptyList());
        ProcessedRecord<Contract> expectedRecord = new ProcessedRecord<>(rowIndex, createContract(contractNumber), Collections.emptyList());

        //when
        List<ProcessedRecord<Contract>> actualRecords = contractImportMapperService.map(USER, Collections.singletonList(contractExcelRow));

        //then
        assertThat(actualRecords).containsExactly(expectedRecord);
    }

    @Test
    public void shouldDetectInvalidContracts() {
        //given
        List<ProcessedRecord<ContractExcelRow>> contractExcelRows = IntStream.rangeClosed(1, DEFAULT_AMOUNT_OF_ROWS)
                .mapToObj(i -> new ProcessedRecord<>(i, createValidContractExcelRow(Integer.toString(i)), Collections.emptyList()))
                .collect(toList());
        contractExcelRows.get(0).getBean().setEffectiveFrom(LocalDate.of(2018, 1, 1));
        contractExcelRows.get(0).getBean().setEffectiveUntil(LocalDate.of(2017, 1, 1));

        //when
        List<ProcessedRecord<Contract>> contracts = contractImportMapperService.map(USER, contractExcelRows);

        //then
        assertThat(contracts.size()).isEqualTo(DEFAULT_AMOUNT_OF_ROWS);

        assertThat(contracts.get(0).getErrors())
                .containsExactly("Effective Until cannot occur sooner than Effective From.");

        contracts.stream().skip(1).forEach(record -> assertThat(record.getErrors()).isEmpty());
    }

    @Test
    public void shouldDetectDuplicateContracts() {
        //given
        List<ProcessedRecord<ContractExcelRow>> contractExcelRows = IntStream.rangeClosed(1, DEFAULT_AMOUNT_OF_ROWS)
                .mapToObj(i -> new ProcessedRecord<>(i, createValidContractExcelRow(Integer.toString(i)), Collections.emptyList()))
                .collect(toList());
        contractExcelRows.add(new ProcessedRecord<>(
                DEFAULT_AMOUNT_OF_ROWS + 1,
                createValidContractExcelRow(Integer.toString(DEFAULT_AMOUNT_OF_ROWS)),
                Collections.emptyList()));

        //when
        List<ProcessedRecord<Contract>> contracts = contractImportMapperService.map(USER, contractExcelRows);

        //then
        assertThat(contracts.size()).isEqualTo(DEFAULT_AMOUNT_OF_ROWS + 1);

        List<String> errors = contracts.get(DEFAULT_AMOUNT_OF_ROWS - 1).getErrors();
        assertThat(errors)
                .containsExactly(String.format("Duplicate contracts found on row(s) %s", DEFAULT_AMOUNT_OF_ROWS + 1));
    }

    @Test
    public void shouldDetectNoConnectionToCarrier() {
        //given
        List<ProcessedRecord<ContractExcelRow>> contractExcelRows = IntStream.rangeClosed(1, DEFAULT_AMOUNT_OF_ROWS)
                .mapToObj(i -> new ProcessedRecord<>(i, createValidContractExcelRow(Integer.toString(i)), Collections.emptyList()))
                .collect(toList());
        contractExcelRows.get(0).getBean().setCarrierScac(CARRIER_SCAC2);

        //when
        List<ProcessedRecord<Contract>> contracts = contractImportMapperService.map(USER, contractExcelRows);

        //then
        assertThat(contracts.size()).isEqualTo(DEFAULT_AMOUNT_OF_ROWS);

        assertThat(contracts.get(0).getErrors())
                .containsExactly(String.format("C-FAST is not configured to use carrier '%s'.", CARRIER_SCAC2));
        contracts.stream().skip(1).forEach(record -> assertThat(record.getErrors()).isEmpty());
    }

    @Test
    public void shouldDetectNACInMultipleCommitments() {
        //given
        List<ProcessedRecord<ContractExcelRow>> contractExcelRows = IntStream.rangeClosed(1, DEFAULT_AMOUNT_OF_ROWS)
                .mapToObj(i -> new ProcessedRecord<>(i, createValidContractExcelRow(Integer.toString(i)), Collections.emptyList()))
                .collect(toList());
        contractExcelRows.get(0).getBean().getCommitments().add(new ContractExcelRow.Commitment(RateType.NAC, 2, "The Account."));

        //when
        List<ProcessedRecord<Contract>> contracts = contractImportMapperService.map(USER, contractExcelRows);

        //then
        assertThat(contracts.size()).isEqualTo(DEFAULT_AMOUNT_OF_ROWS );

        assertThat(contracts.get(0).getErrors())
                .containsExactly("A named account cannot appear multiple times in a contract.");
    }

    @Test
    public void shouldCorrectlyMapContractExcelRowToContract() {
        //given
        List<ProcessedRecord<ContractExcelRow>> contractExcelRows = IntStream.rangeClosed(1, DEFAULT_AMOUNT_OF_ROWS)
                .mapToObj(i -> new ProcessedRecord<>(i, createValidContractExcelRow(Integer.toString(i)), Collections.emptyList()))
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
                .carrierScac(CARRIER_SCAC1)
                .comment(COMMENT)
                .contractId(contractNumber)
                .effectiveFrom(EFFECTIVE_FROM)
                .effectiveUntil(EFFECTIVE_UNTIL)
                .commitments(new ArrayList<>(Collections.singletonList(new ContractExcelRow.Commitment(RateType.NAC, MQC, "The Account Alias"))))
                .build();
    }

    private Contract createContractFrom(ContractExcelRow contractExcelRow) {
        Contract contract = Contract.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .carrierName("Carrier " + CARRIER_SCAC1)
                .contractNumber(contractExcelRow.getContractId())
                .carrierParticipantId(CARRIER_ID1)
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

    private Contract createContract(String contractNumber) {
        Contract contract = Contract.builder()
                .contractNumber(contractNumber)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .carrierParticipantId(CARRIER_ID1)
                .effectiveFrom(EFFECTIVE_FROM)
                .effectiveUntil(EFFECTIVE_UNTIL)
                .carrierName("Carrier" + CARRIER_SCAC1)
                .comments(COMMENT)
                .commitments(Collections.singletonList(Commitment.builder().rateType(RateType.NAC).mqcsInTEUs(MQC).accountKey(ACCOUNT_KEY).accountName(ACCOUNT_NAME).build()))
                .build();
        contract.setUniqueId(contract.constructPrimaryKey());
        return contract;
    }
}
