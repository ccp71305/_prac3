package com.inttra.mercury.cam.excel.forecast.mapper;

import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractByIdFinder;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.Cell;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.excel.forecast.ExcelColumn;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.validator.ContractValidator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.inttra.mercury.cam.core.model.RateType.NAC;
import static com.inttra.mercury.cam.core.service.message.ErrorString.wrap;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CONTRACT_EXPIRED;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CONTRACT_NUMBER_IS_INVALID;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CONTRACT_WITHOUT_CARRIER;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.INVALID_RATE_TYPE_PREFERENCE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.SERVICE_DOESNT_BELONG_TO_CARRIER;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.SERVICE_WITHOUT_CARRIER;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class AllocationPreferenceMapperTest {

    private static final int CARRIER_PARTICIPANT_ID = 42;
    private static final String CARRIER_SERVICE_NAME = "Amazonia Caribbean Express - Southbound";
    private static final int CARRIER_SERVICE_ID = 12;
    private static final String CONTRACT_NUMBER = "12345678911111Abc";
    private static final int USER_COMPANY_ID = 1000;
    private static final int GLOBAL_PARTICIPANT_ID = 1;

    private static final int FIRST_PREFERENCE = 0;
    private static final int SECOND_PREFERENCE = 1;
    private static final int THIRD_PREFERENCE = 2;

    private static final Contract CONTRACT = Contract.builder().build();

    @Mock
    private ContractByIdFinder contractByIdFinder;
    @Mock
    private CarrierServiceServiceClient carrierServiceClientMock;
    @Mock
    private CarrierMapper carrierMapperMock;
    @Mock
    private ContractValidator contractValidatorMock;
    @Mock
    private TenantContext userMock;

    @InjectMocks
    private AllocationPreferenceMapper mapper;

    @Before
    public void setUp() {
        initUser();
        initCarrierMapperMock();
        initContractValidatorMock();
        initCarrierServiceMock();
        initContractServiceMock();
    }

    @Test
    public void shouldReturnMappedFirstPreferences() {
        //given
        ExcelRow row = createEmptyRow();
        row = fillPreference(row, FIRST_PREFERENCE,
                NAC.name(), "MAEU - Maersk", CONTRACT_NUMBER + " (18-Dec-2017-19-Dec-2017)", CARRIER_SERVICE_NAME);

        //when
        Result<AllocationPreference> actual = mapper.map(FIRST_PREFERENCE, row, userMock);

        //then
        verifyMappedPreference(actual);
    }

    @Test
    public void shouldReturnMappedSecondPreference() {
        //given
        ExcelRow row = createEmptyRow();
        row = fillPreference(row, SECOND_PREFERENCE,
                NAC.name(), "MAEU - Maersk", CONTRACT_NUMBER + " (18-Dec-2017-19-Dec-2017)", CARRIER_SERVICE_NAME);

        //when
        Result<AllocationPreference> actual = mapper.map(SECOND_PREFERENCE, row, userMock);

        //then
        verifyMappedPreference(actual);
    }

    @Test
    public void shouldReturnMappedThirdPreference() {
        //given
        ExcelRow row = createEmptyRow();
        row = fillPreference(row, THIRD_PREFERENCE,
                NAC.name(), "MAEU - Maersk", CONTRACT_NUMBER + " (18-Dec-2017-19-Dec-2017)", CARRIER_SERVICE_NAME);

        //when
        Result<AllocationPreference> actual = mapper.map(THIRD_PREFERENCE, row, userMock);

        //then
        verifyMappedPreference(actual);
    }

    @Test
    public void shouldTreatPreferenceAsNotSpecifiedIfNoRateTypeFilled() {
        //given
        ExcelRow row = fillPreference(createEmptyRow(), FIRST_PREFERENCE,
                null, "MAEU - Maersk", CONTRACT_NUMBER + " (18-Dec-2017-19-Dec-2017)", CARRIER_SERVICE_NAME);

        //when
        Result<AllocationPreference> actual = mapper.map(FIRST_PREFERENCE, row, userMock);

        //then
        assertThat(actual.isSuccess()).isTrue();
        assertThat(actual.isPresent()).isFalse();
    }

    @Test
    public void shouldReturnFailureOnInvalidRateType() {
        //given
        ExcelRow row = fillPreference(createEmptyRow(), FIRST_PREFERENCE,
                "Fake", "MAEU - Maersk", CONTRACT_NUMBER + " (18-Dec-2017-19-Dec-2017)", CARRIER_SERVICE_NAME);

        //when
        Result<AllocationPreference> actual = mapper.map(FIRST_PREFERENCE, row, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(wrap(INVALID_RATE_TYPE_PREFERENCE, "Fake"));
    }

    @Test
    public void shouldReturnFailureForNonExistingContract() {
        //given
        given(contractByIdFinder.getContractById(eq(CONTRACT_NUMBER), eq(LocalDate.of(2017, 12, 18)), eq(LocalDate.of(2017, 12, 19)), eq(USER_COMPANY_ID)))
                .willReturn(Optional.empty());

        ExcelRow row = fillPreference(createEmptyRow(), FIRST_PREFERENCE,
                NAC.name(), "MAEU - Maersk", CONTRACT_NUMBER + " (18-Dec-2017-19-Dec-2017)", CARRIER_SERVICE_NAME);

        //when
        Result<AllocationPreference> actual = mapper.map(FIRST_PREFERENCE, row, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(wrap(CONTRACT_NUMBER_IS_INVALID, CONTRACT_NUMBER));
    }

    @Test
    public void shouldReturnFailureForExpiredContract() {
        //given
        given(contractValidatorMock.hasExpired(eq(CONTRACT))).willReturn(true);
        ExcelRow row = fillPreference(createEmptyRow(), FIRST_PREFERENCE,
                NAC.name(), "MAEU - Maersk", CONTRACT_NUMBER + " (18-Dec-2017-19-Dec-2017)", CARRIER_SERVICE_NAME);

        //when
        Result<AllocationPreference> actual = mapper.map(FIRST_PREFERENCE, row, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(wrap(CONTRACT_EXPIRED, CONTRACT_NUMBER));
    }

    @Test
    public void shouldSkipNonFilledContract() {
        //given
        ExcelRow row = createEmptyRow();
        row = fillPreference(row, FIRST_PREFERENCE,
                NAC.name(), "MAEU - Maersk", null, CARRIER_SERVICE_NAME);

        //when
        Result<AllocationPreference> actual = mapper.map(FIRST_PREFERENCE, row, userMock);

        //then
        assertThat(actual.isPresent()).isTrue();
        assertThat(actual.get().getContractId()).isNull();
        assertThat(actual.get().getContractNumber()).isNull();
    }

    @Test
    public void shouldReturnFailureIfServiceDoesntBelongToCarrier() {
        //given
        given(carrierServiceClientMock.findServicesBy(eq(CARRIER_PARTICIPANT_ID), any(), any(), any(), eq(CARRIER_SERVICE_NAME)))
                .willReturn(emptyList());

        ExcelRow row = createEmptyRow();
        row = fillPreference(row, FIRST_PREFERENCE,
                NAC.name(), "MAEU - Maersk", null, CARRIER_SERVICE_NAME);

        //when
        Result<AllocationPreference> actual = mapper.map(FIRST_PREFERENCE, row, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(wrap(SERVICE_DOESNT_BELONG_TO_CARRIER, CARRIER_SERVICE_NAME, "MAEU"));
    }

    @Test
    public void shouldReturnNoServiceIfServiceBlank() {
        //given
        ExcelRow row = createEmptyRow();
        row = fillPreference(row, FIRST_PREFERENCE,
                NAC.name(), "MAEU - Maersk", null, " ");

        //when
        Result<AllocationPreference> actual = mapper.map(FIRST_PREFERENCE, row, userMock);

        //then
        assertThat(actual.isPresent()).isTrue();
        assertThat(actual.get().getServiceId()).isNull();
        assertThat(actual.get().getServiceName()).isNull();
    }


    @Test
    public void shouldNonMapCarrierServiceIfCarrierNotFound() {
        //given
        given(carrierMapperMock.map(any(), eq(userMock))).willReturn(Result.success());

        ExcelRow row = createEmptyRow();
        row = fillPreference(row, FIRST_PREFERENCE,
                NAC.name(), "MAEU - Maersk", null, CARRIER_SERVICE_NAME);

        //when
        Result<AllocationPreference> actual = mapper.map(FIRST_PREFERENCE, row, userMock);

        //then
        assertThat(actual.isPresent()).isTrue();
        assertThat(actual.get().getServiceId()).isNull();
        assertThat(actual.get().getServiceName()).isNull();
    }

    @Test
    public void shouldNotAcceptContractWithoutCarrier() {
        //given
        given(carrierMapperMock.map(any(), eq(userMock))).willReturn(Result.success());

        ExcelRow row = createEmptyRow();
        row = fillPreference(row, FIRST_PREFERENCE,
                NAC.name(), null, CONTRACT_NUMBER + " (18-Dec-2017-19-Dec-2017)", null);

        //when
        Result<AllocationPreference> actual = mapper.map(FIRST_PREFERENCE, row, userMock);

        //then
        assertThat(actual.isPresent()).isFalse();
        assertThat(actual.getErrors()).contains(wrap(CONTRACT_WITHOUT_CARRIER));
    }

    @Test
    public void shouldNotAcceptServiceWithoutCarrier() {
        //given
        given(carrierMapperMock.map(any(), eq(userMock))).willReturn(Result.success());

        ExcelRow row = createEmptyRow();
        row = fillPreference(row, FIRST_PREFERENCE,
                NAC.name(), null, null, CARRIER_SERVICE_NAME);

        //when
        Result<AllocationPreference> actual = mapper.map(FIRST_PREFERENCE, row, userMock);

        //then
        assertThat(actual.isPresent()).isFalse();
        assertThat(actual.getErrors()).contains(wrap(SERVICE_WITHOUT_CARRIER));
    }

    private void verifyMappedPreference(Result<AllocationPreference> actual) {
        assertThat(actual.isPresent()).isTrue();
        assertThat(actual.get().getRateType()).isEqualTo(RateType.NAC);
        assertThat(actual.get().getCarrierParticipantId()).isEqualTo(CARRIER_PARTICIPANT_ID);
        assertThat(actual.get().getContractId()).isEqualTo("1|" + CONTRACT_NUMBER.toUpperCase() + "|17518|17519");
        assertThat(actual.get().getContractNumber()).isEqualTo(CONTRACT_NUMBER);
        assertThat(actual.get().getServiceName()).isEqualTo(CARRIER_SERVICE_NAME);
    }

    private ExcelRow fillPreference(ExcelRow row, int preferenceIndex, String rateType, String carrier, String contract, String service) {
        int startColumnIndex = ExcelColumn.AP_START_COLUMN + ExcelColumn.AP_COLUMN_AMOUNT * preferenceIndex;
        Map<Integer, String> columnValues = new HashMap<>();
        columnValues.put(startColumnIndex + ExcelColumn.AP_RATE_TYPE, rateType);
        columnValues.put(startColumnIndex + ExcelColumn.AP_CARRIER, carrier);
        columnValues.put(startColumnIndex + ExcelColumn.AP_CONTRACT, contract);
        columnValues.put(startColumnIndex + ExcelColumn.AP_PREFERRED_SERVICE, service);

        List<Cell> cells = new ArrayList<>();
        for (int i = 0; i < row.getCells().size(); i++) {
            if (columnValues.containsKey(i)) {
                cells.add(new Cell(columnValues.get(i)));
            } else {
                cells.add(new Cell(row.getColumnValue(i)));
            }
        }

        return ExcelRow.fromCells(row.getRowIndex(), cells);
    }

    private ExcelRow createEmptyRow() {
        int preferencesTotalAmount = 3;
        List<Cell> cells = new ArrayList<>();
        for (int i = 0; i < ExcelColumn.AP_START_COLUMN + ExcelColumn.AP_COLUMN_AMOUNT * preferencesTotalAmount; i++) {
            cells.add(Cell.empty());
        }

        return ExcelRow.fromCells(0, cells);
    }

    private void initCarrierMapperMock() {
        NetworkParticipant carrierParticipant = new NetworkParticipant();
        carrierParticipant.setId(CARRIER_PARTICIPANT_ID);
        carrierParticipant.setScacCode("MAEU");
        given(carrierMapperMock.map("MAEU - Maersk", userMock)).willReturn(Result.success(carrierParticipant));
    }

    private void initContractValidatorMock() {
        given(contractValidatorMock.hasExpired(eq(CONTRACT))).willReturn(false);
    }

    private void initCarrierServiceMock() {
        CarrierService service = new CarrierService();
        service.setId(CARRIER_SERVICE_ID);
        service.setName(CARRIER_SERVICE_NAME);
        given(carrierServiceClientMock.findServicesBy(CARRIER_PARTICIPANT_ID, null, null, null, CARRIER_SERVICE_NAME))
                .willReturn(singletonList(service));
    }

    private void initUser() {
        given(userMock.getCompanyId()).willReturn(USER_COMPANY_ID);
        given(userMock.getGlobalParticipantId()).willReturn(GLOBAL_PARTICIPANT_ID);
    }

    private void initContractServiceMock() {
        given(contractByIdFinder.getContractById(eq(CONTRACT_NUMBER), eq(LocalDate.of(2017, 12, 18)), eq(LocalDate.of(2017, 12, 19)), eq(USER_COMPANY_ID)))
                .willReturn(Optional.of(CONTRACT));
    }
}