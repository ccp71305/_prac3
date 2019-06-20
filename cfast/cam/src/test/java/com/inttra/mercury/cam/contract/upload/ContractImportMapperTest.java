package com.inttra.mercury.cam.contract.upload;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.cam.contract.model.Account;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractImportMapper;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.model.MqcType;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.service.external.CachingCompanyToParticipantResolver;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.contract.CommitmentExcelRecord;
import com.inttra.mercury.cam.excel.contract.ContractExcelRecord;
import com.inttra.mercury.cam.forecast.validator.PartnershipValidator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static com.inttra.atlantida.helper.ErrorString.wrap;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ContractImportMapperTest {
    private static final String CARRIER_SCAC1 = "123";
    private static final String CARRIER_SCAC2 = "124";
    private static final String VERSION_NUMBER = "Version Number";
    private static final int CARRIER_ID1 = 199;
    private static final int CARRIER_ID2 = 152;
    private static final int GLOBAL_PARTICIPANT_ID = 123;
    private static final String ACCOUNT_NAME = "The Account";
    private static final String ACCOUNT_KEY = "Key";
    private static final LocalDate EFFECTIVE_FROM = LocalDate.of(2018, 1, 1);
    private static final LocalDate EFFECTIVE_UNTIL = LocalDate.of(2019, 1, 1);
    private static final String COMMENT = "No comment";
    private static final int MQC = 2;

    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClient;

    @Mock
    private CustomerService customerService;

    @Mock
    private PartnershipValidator partnershipValidator;

    @Mock
    private InttraSecurityContext inttraSecurityContext;

    @Mock
    private CachingCompanyToParticipantResolver cachingCompanyToParticipantResolver;

    @InjectMocks
    private ContractImportMapper contractImportMapper;

    private ProcessedRecord<ContractExcelRecord> contractExcelRowToMap;

    private final Map<String, Integer> carrierIdByScac = ImmutableMap.of(
            CARRIER_SCAC1, CARRIER_ID1,
            CARRIER_SCAC2, CARRIER_ID2);
    private final Map<Integer, Boolean> validityByCarrierId = ImmutableMap.of(
            CARRIER_ID1, true,
            CARRIER_ID2, false);

    @Before
    public void setUp() throws Exception {
        contractExcelRowToMap = new ProcessedRecord<>(2, createValidContractExcelRow("CRC21"), Collections.emptyList());

        given(inttraSecurityContext.getCompanyId())
                .willReturn(1337);

        given(cachingCompanyToParticipantResolver.getGlobalParticipantId(any()))
                .willReturn(GLOBAL_PARTICIPANT_ID);

        given(networkParticipantServiceClient.findNetworkParticipantByScac(any()))
                .willAnswer(invocationOnMock -> {
                    String scac = invocationOnMock.getArgument(0);
                    return Optional.of(NetworkParticipant.builder()
                            .scacCode(scac)
                            .name("Carrier" + scac)
                            .id(carrierIdByScac.get(scac))
                            .build());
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
    public void shouldSuccessfullyMapContract() {
        //given
        final int rowIndex = 1;
        final String contractNumber = "Contract Number 1";
        ProcessedRecord<ContractExcelRecord> contractExcelRow =
                new ProcessedRecord<>(rowIndex, createValidContractExcelRow(contractNumber), Collections.emptyList());
        ProcessedRecord<Contract> expectedRecord = new ProcessedRecord<>(rowIndex, createContract(contractNumber), Collections.emptyList());

        //when
        ProcessedRecord<Contract> actualRecord = contractImportMapper.map(contractExcelRow);

        //then
        assertThat(actualRecord).isEqualTo(expectedRecord);
    }

    @Test
    public void shouldDetectInvalidContracts() {
        //given
        contractExcelRowToMap.getBean().setEffectiveFrom(LocalDate.of(2018, 1, 1));
        contractExcelRowToMap.getBean().setEffectiveUntil(LocalDate.of(2017, 1, 1));

        //when
        ProcessedRecord<Contract> contract = contractImportMapper.map(contractExcelRowToMap);

        //then
        assertThat(contract.getErrors())
                .containsExactly(wrap("Effective Until cannot occur sooner than Effective From."));
    }

    @Test
    public void shouldDetectNoConnectionToCarrier() {
        //given
        contractExcelRowToMap.getBean().setCarrierScac(CARRIER_SCAC2);

        //when
        ProcessedRecord<Contract> contract = contractImportMapper.map(contractExcelRowToMap);

        //then
        assertThat(contract.getErrors())
                .containsExactly(wrap("C-FAST is not configured to use carrier '%s'.", CARRIER_SCAC2));
    }

    @Test
    public void shouldDetectNACInMultipleCommitments() {
        //given
        contractExcelRowToMap.getBean().getCommitments().add(new CommitmentExcelRecord(RateType.NAC, 2,
                Collections.singletonList(ACCOUNT_NAME)));

        //when
        ProcessedRecord<Contract> contract = contractImportMapper.map(contractExcelRowToMap);

        //then
        assertThat(contract.getErrors())
                .containsExactly(wrap("A named account cannot appear multiple times in a contract."));
    }

    @Test
    public void shouldCorrectlyMapContractExcelRowToContract() {
        //given
        Contract expectedContract = createContractFrom(contractExcelRowToMap.getBean());

        //when
        ProcessedRecord<Contract> contract = contractImportMapper.map(contractExcelRowToMap);

        //then
        assertThat(contract.getBean()).isEqualTo(expectedContract);
    }

    @Test
    public void shouldNotMapWithBothContractLvlMqcAndTermMqc() {
        //given
        contractExcelRowToMap.getBean().setContractMqc(22);
        contractExcelRowToMap.getBean().getCommitments().add(new CommitmentExcelRecord(RateType.FAK, 245, Collections.emptyList()));

        //when
        ProcessedRecord<Contract> contract = contractImportMapper.map(contractExcelRowToMap);

        //then
        assertThat(contract.getErrors()).containsExactly(wrap(ErrorMessages.BOTH_MQCS_PROVIDED));
    }

    private ContractExcelRecord createValidContractExcelRow(String contractNumber) {
        return ContractExcelRecord.builder()
                .carrierScac(CARRIER_SCAC1)
                .comment(COMMENT)
                .contractId(contractNumber)
                .effectiveFrom(EFFECTIVE_FROM)
                .effectiveUntil(EFFECTIVE_UNTIL)
                .contractVersionNumber(VERSION_NUMBER)
                .commitments(new ArrayList<>(
                        Collections.singletonList(new CommitmentExcelRecord(RateType.NAC, MQC,
                                Collections.singletonList(ACCOUNT_NAME)))))
                .build();
    }

    private Contract createContractFrom(ContractExcelRecord contractExcelRecord) {
        Contract contract = Contract.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .carrierName("Carrier" + CARRIER_SCAC1)
                .contractNumber(contractExcelRecord.getContractId())
                .carrierParticipantId(CARRIER_ID1)
                .mqcType(MqcType.TERM)
                .comments(contractExcelRecord.getComment())
                .effectiveFrom(contractExcelRecord.getEffectiveFrom())
                .effectiveUntil(contractExcelRecord.getEffectiveUntil())
                .contractVersionNumber(contractExcelRecord.getContractVersionNumber())
                .commitments(contractExcelRecord.getCommitments().stream().map(this::createCommitmentFrom).collect(toList()))
                .build();
        contract.setUniqueId(contract.constructPrimaryKey());
        return contract;
    }

    private Commitment createCommitmentFrom(CommitmentExcelRecord commitmentRaw) {
        return Commitment.builder()
                .accounts(commitmentRaw.getAccountAliases().stream()
                        .map(alias -> new Account("Key", alias))
                        .collect(toList()))
                .mqcsInTEUs(commitmentRaw.getMqc())
                .rateType(commitmentRaw.getRateType())
                .build();
    }

    private Contract createContract(String contractNumber) {
        Commitment commitment = Commitment.builder()
                .rateType(RateType.NAC)
                .mqcsInTEUs(MQC)
                .accounts(Collections.singletonList(Account.builder()
                        .name(ACCOUNT_NAME).key(ACCOUNT_KEY).build()))
                .build();
        Contract contract = Contract.builder()
                .contractNumber(contractNumber)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .carrierParticipantId(CARRIER_ID1)
                .effectiveFrom(EFFECTIVE_FROM)
                .effectiveUntil(EFFECTIVE_UNTIL)
                .contractVersionNumber(VERSION_NUMBER)
                .carrierName("Carrier" + CARRIER_SCAC1)
                .comments(COMMENT)
                .mqcType(MqcType.TERM)
                .commitments(Collections.singletonList(commitment))
                .build();
        contract.setUniqueId(contract.constructPrimaryKey());
        return contract;
    }
}
