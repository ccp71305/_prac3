package com.inttra.mercury.cam.supply.service;

import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class SupplyMatcherTest {

    private SupplyByPreferenceMatcher testInstance = new SupplyByPreferenceMatcher();

    @Test
    public void shouldSuccessfullyMatchSupplyByPreference() {
        //given
        AllocationPreference preference = createPreference(RateType.NAC, 42, "contractid", 18);
        Supply supply = createSupply(RateType.NAC, 42, "contractid", 18);

        //when
        boolean actual = testInstance.isMatching(preference, supply);

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldCheckRateType() {
        //given
        AllocationPreference preference = createPreference(RateType.NAC, 42, "contractid", 18);
        Supply supply = createSupply(RateType.FAK, 42, "contractid", 18);

        //when
        boolean actual = testInstance.isMatching(preference, supply);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldCheckCarrier() {
        //given
        AllocationPreference preference = createPreference(RateType.NAC, 42, "contractid", 18);
        Supply supply = createSupply(RateType.NAC, 41, "contractid", 18);

        //when
        boolean actual = testInstance.isMatching(preference, supply);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldCheckContract() {
        //given
        AllocationPreference preference = createPreference(RateType.NAC, 42, "contractid", 18);
        Supply supply = createSupply(RateType.NAC, 42, "_contractid", 18);

        //when
        boolean actual = testInstance.isMatching(preference, supply);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldCheckService() {
        //given
        AllocationPreference preference = createPreference(RateType.NAC, 42, "contractid", 18);
        Supply supply = createSupply(RateType.NAC, 42, "contractid", 918);

        //when
        boolean actual = testInstance.isMatching(preference, supply);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldMatchCarrierIfNotSpecified() {
        //given
        AllocationPreference preference = createPreference(RateType.NAC, null, "contractid", 18);
        Supply supply = createSupply(RateType.NAC, 42, "contractid", 18);

        //when
        boolean actual = testInstance.isMatching(preference, supply);

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldMatchContractIfNotSpecified() {
        //given
        AllocationPreference preference = createPreference(RateType.NAC, 42, null, 18);
        Supply supply = createSupply(RateType.NAC, 42, "contractid", 18);

        //when
        boolean actual = testInstance.isMatching(preference, supply);

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldMatchServiceIfNotSpecified() {
        //given
        AllocationPreference preference = createPreference(RateType.NAC, 42, "contractid", null);
        Supply supply = createSupply(RateType.NAC, 42, "contractid", 18);

        //when
        boolean actual = testInstance.isMatching(preference, supply);

        //then
        assertThat(actual).isTrue();
    }

    private AllocationPreference createPreference(RateType rateType, Integer carrierParticipantId, String contractId, Integer serviceId) {
        AllocationPreference allocationPreference = new AllocationPreference();
        allocationPreference.setRateType(rateType);
        allocationPreference.setCarrierParticipantId(carrierParticipantId);
        allocationPreference.setContractId(contractId);
        allocationPreference.setServiceId(serviceId);
        return allocationPreference;
    }

    private Supply createSupply(RateType rateType, int carrierParticipantId, String contractId, int serviceId) {
        Supply supply = new Supply();
        supply.setRateType(rateType);
        supply.setDetails(new SupplyDetails());
        supply.getDetails().setCarrierParticipantId(carrierParticipantId);
        supply.getDetails().setContractId(contractId);
        supply.getDetails().setServiceId(serviceId);
        return supply;
    }
}