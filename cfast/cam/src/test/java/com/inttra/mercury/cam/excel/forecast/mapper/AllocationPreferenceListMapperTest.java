package com.inttra.mercury.cam.excel.forecast.mapper;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.validator.AllocationPreferenceValidator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static com.inttra.mercury.cam.core.service.message.ErrorString.wrap;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CARRIER_AND_CONTRACT_REQUIRED_FOR_NAC;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.NAC_AFTER_FAK_NOT_ALLOWED;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class AllocationPreferenceListMapperTest {

    @Mock
    private AllocationPreferenceMapper allocationPreferenceMapperMock;
    @Mock
    private AllocationPreferenceValidator allocationPreferenceValidatorMock;
    @Mock
    private TenantContext userMock;

    @InjectMocks
    private AllocationPreferenceListMapper mapper;

    @Before
    public void setUp() {
        given(allocationPreferenceValidatorMock.hasCarrierAndContract(any())).willReturn(true);
        given(allocationPreferenceValidatorMock.isFAKWithoutCarrierTheLastOne(any())).willReturn(true);
    }

    @Test
    public void shouldReturnPreferenceList() {
        //given
        given(allocationPreferenceMapperMock.map(eq(0), any(), eq(userMock))).willReturn(Result.success(new AllocationPreference()));
        given(allocationPreferenceMapperMock.map(eq(1), any(), eq(userMock))).willReturn(Result.success(new AllocationPreference()));
        given(allocationPreferenceMapperMock.map(eq(2), any(), eq(userMock))).willReturn(Result.success(new AllocationPreference()));

        //when
        Result<List<AllocationPreference>> actual = mapper.map(ExcelRow.fromCells(0, emptyList()), ExcelRow.fromCells(0, emptyList()), userMock);

        //then
        assertThat(actual.isPresent()).isTrue();
        assertThat(actual.get()).hasSize(3);
    }

    @Test
    public void shouldSkipNonFilledPreferences() {
        //given
        given(allocationPreferenceMapperMock.map(eq(0), any(), eq(userMock))).willReturn(Result.success(new AllocationPreference()));
        given(allocationPreferenceMapperMock.map(eq(1), any(), eq(userMock))).willReturn(Result.success());
        given(allocationPreferenceMapperMock.map(eq(2), any(), eq(userMock))).willReturn(Result.success());

        //when
        Result<List<AllocationPreference>> actual = mapper.map(ExcelRow.fromCells(0, emptyList()), ExcelRow.fromCells(0, emptyList()), userMock);

        //then
        assertThat(actual.isPresent()).isTrue();
        assertThat(actual.get()).hasSize(1);
    }

    @Test
    public void shouldReturnFailureIfAnyPreferenceMappingFailed() {
        //given
        given(allocationPreferenceMapperMock.map(eq(0), any(), eq(userMock))).willReturn(Result.success(new AllocationPreference()));
        given(allocationPreferenceMapperMock.map(eq(1), any(), eq(userMock)))
                .willReturn(Result.failure(wrap("1 mapping failed")));
        given(allocationPreferenceMapperMock.map(eq(2), any(), eq(userMock)))
                .willReturn(Result.failure(wrap("2 mapping failed")));

        //when
        Result<List<AllocationPreference>> actual = mapper.map(ExcelRow.fromCells(0, emptyList()), ExcelRow.fromCells(0, emptyList()), userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors())
                .contains(wrap("1 mapping failed"))
                .contains(wrap("2 mapping failed"));
    }

    @Test
    public void shouldReturnFailuresIfPreferencesValidationFailed() {
        //given
        given(allocationPreferenceValidatorMock.isFAKWithoutCarrierTheLastOne(any())).willReturn(false);
        given(allocationPreferenceValidatorMock.hasCarrierAndContract(any())).willReturn(false);

        AllocationPreference preference = new AllocationPreference();
        preference.setRateType(RateType.NAC);
        
        given(allocationPreferenceMapperMock.map(eq(0), any(), eq(userMock))).willReturn(Result.success(preference));
        given(allocationPreferenceMapperMock.map(eq(1), any(), eq(userMock))).willReturn(Result.success(new AllocationPreference()));
        given(allocationPreferenceMapperMock.map(eq(2), any(), eq(userMock))).willReturn(Result.success(new AllocationPreference()));

        //when
        Result<List<AllocationPreference>> actual = mapper.map(ExcelRow.fromCells(0, emptyList()), ExcelRow.fromCells(0, emptyList()), userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors())
                .contains(wrap(NAC_AFTER_FAK_NOT_ALLOWED))
                .contains(wrap(CARRIER_AND_CONTRACT_REQUIRED_FOR_NAC));
    }

}