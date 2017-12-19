package com.inttra.mercury.cam.forecast.service.validator;

import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.validator.AllocationPreferenceValidator;
import org.junit.Test;

import java.util.List;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;

public class AllocationPreferenceValidatorTest {

    private AllocationPreferenceValidator validator = new AllocationPreferenceValidator();

    @Test
    public void shouldReturnFalseIfNACGoesAfterFAK() {
        //given
        AllocationPreference nacPreference = new AllocationPreference();
        nacPreference.setRateType(RateType.NAC);

        AllocationPreference fakPreference = new AllocationPreference();
        fakPreference.setRateType(RateType.FAK);

        List<AllocationPreference> preferences = asList(fakPreference, fakPreference, nacPreference);

        //when
        boolean actual = validator.isCorrectOrder(preferences);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldReturnTrueIfNoNACPreferences() {
        //given
        AllocationPreference fakPreference = new AllocationPreference();
        fakPreference.setRateType(RateType.FAK);

        List<AllocationPreference> preferences = asList(fakPreference, fakPreference, fakPreference);

        //when
        boolean actual = validator.isCorrectOrder(preferences);

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldReturnTrueIfNoNACAfterFAK() {
        //given
        AllocationPreference nacPreference = new AllocationPreference();
        nacPreference.setRateType(RateType.NAC);

        AllocationPreference fakPreference = new AllocationPreference();
        nacPreference.setRateType(RateType.FAK);

        List<AllocationPreference> preferences = asList(nacPreference, fakPreference, fakPreference);

        //when
        boolean actual = validator.isCorrectOrder(preferences);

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