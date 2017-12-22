package com.inttra.mercury.cam.forecast.service.validator;

import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.validator.AllocationPreferenceValidator;
import org.junit.Test;

import java.util.List;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;

public class AllocationPreferenceValidatorTest {

    private AllocationPreferenceValidator validator = new AllocationPreferenceValidator();

    @Test
    public void shouldReturnFalseOnMoreThanOnePrefefencesWithoutCarrier() {
        //given
        AllocationPreference nacPreference = new AllocationPreference();
        nacPreference.setRateType(RateType.FAK);

        AllocationPreference fakPreference = new AllocationPreference();
        fakPreference.setRateType(RateType.FAK);

        List<AllocationPreference> preferences = asList(fakPreference, fakPreference, nacPreference);

        //when
        boolean actual = validator.isFAKWithoutCarrierTheLastOne(preferences);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldReturnFalseIfLowLevelPreferenceGoesBeforeHigherPreference() {
        //given
        AllocationPreference fakWithCarrier = new AllocationPreference();
        fakWithCarrier.setRateType(RateType.FAK);
        fakWithCarrier.setCarrierParticipantId(1);

        AllocationPreference fak = new AllocationPreference();
        fak.setRateType(RateType.FAK);

        List<AllocationPreference> preferences = asList(fak, fakWithCarrier);

        //when
        boolean actual = validator.isFAKWithoutCarrierTheLastOne(preferences);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldReturnTrueIfNoNACPreferences() {
        //given
        AllocationPreference fak = new AllocationPreference();
        fak.setRateType(RateType.FAK);

        List<AllocationPreference> preferences = singletonList(fak);

        //when
        boolean actual = validator.isFAKWithoutCarrierTheLastOne(preferences);

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldReturnTrueIfCarrierIdAndContractIdArePresent() {
        //given
        AllocationPreference preference = new AllocationPreference();
        preference.setContractId("1584657|2017-12-30|2017-12-31");
        preference.setCarrierParticipantId(1);

        //when
        boolean actual = validator.hasCarrierAndContract(preference);

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldReturnFalseIfCarrierIdNotPresent() {
        //given
        AllocationPreference preference = new AllocationPreference();
        preference.setContractId("1584657|2017-12-30|2017-12-31");

        //when
        boolean actual = validator.hasCarrierAndContract(preference);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldReturnFalseIfContractIdNotPresent() {
        //given
        AllocationPreference preference = new AllocationPreference();
        preference.setCarrierParticipantId(1);

        //when
        boolean actual = validator.hasCarrierAndContract(preference);

        //then
        assertThat(actual).isFalse();
    }


}