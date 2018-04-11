package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.inttra.mercury.cfast.dashboards.carrier.predicate.ContractSummaryContractPredicate;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import org.junit.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

public class ContractSummaryContractPredicateTest {
    private static final LocalDate NOW = LocalDate.of(2018, 4, 4);
    private static final int CARRIER_ID = 123;
    private static final int GLOBAL_PARTICIPANT_ID = 119;

    @Test
    public void shouldTestPositiveForMatchingCarrierId() {
        //given
        final LightContract lightContract =
                createLightContract(CARRIER_ID, NOW.minusYears(1), NOW.plusYears(1));
        final ContractSummaryContractPredicate predicate =
                new ContractSummaryContractPredicate(GLOBAL_PARTICIPANT_ID, CARRIER_ID, NOW, ContractStatus.ACTIVE);

        //when
        final boolean test = predicate.test(lightContract);

        //then
        assertThat(test).isTrue();
    }

    @Test
    public void shouldTestNegativeForNoMatchingCarrierId() {
        //given
        final LightContract lightContract =
                createLightContract(CARRIER_ID + 1, NOW.minusYears(1), NOW.plusYears(1));
        final ContractSummaryContractPredicate predicate =
                new ContractSummaryContractPredicate(GLOBAL_PARTICIPANT_ID, CARRIER_ID, NOW, ContractStatus.ACTIVE);

        //when
        final boolean test = predicate.test(lightContract);

        //then
        assertThat(test).isFalse();
    }

    @Test
    public void shouldTestPositiveForMatchingActiveContract() {
        //given
        final LightContract lightContract =
                createLightContract(CARRIER_ID, NOW.minusYears(1), NOW.plusYears(1));
        final ContractSummaryContractPredicate predicate =
                new ContractSummaryContractPredicate(GLOBAL_PARTICIPANT_ID, CARRIER_ID, NOW, ContractStatus.ACTIVE);

        //when
        final boolean test = predicate.test(lightContract);

        //then
        assertThat(test).isTrue();
    }

    @Test
    public void shouldTestNegativeForNoMatchingActiveContract() {
        //given
        final LightContract lightContract =
                createLightContract(CARRIER_ID, NOW.plusYears(1), NOW.plusYears(2));
        final ContractSummaryContractPredicate predicate =
                new ContractSummaryContractPredicate(GLOBAL_PARTICIPANT_ID, CARRIER_ID, NOW, ContractStatus.ACTIVE);

        //when
        final boolean test = predicate.test(lightContract);

        //then
        assertThat(test).isFalse();
    }

    @Test
    public void shouldTestPositiveForMatchingFutureContract() {
        //given
        final LightContract lightContract =
                createLightContract(CARRIER_ID, NOW.plusYears(1), NOW.plusYears(2));
        final ContractSummaryContractPredicate predicate =
                new ContractSummaryContractPredicate(GLOBAL_PARTICIPANT_ID, CARRIER_ID, NOW, ContractStatus.FUTURE);

        //when
        final boolean test = predicate.test(lightContract);

        //then
        assertThat(test).isTrue();
    }

    @Test
    public void shouldTestNegativeForNoMatchingFutureContract() {
        //given
        final LightContract lightContract =
                createLightContract(CARRIER_ID, NOW.minusYears(2), NOW.minusYears(1));
        final ContractSummaryContractPredicate predicate =
                new ContractSummaryContractPredicate(GLOBAL_PARTICIPANT_ID, CARRIER_ID, NOW, ContractStatus.FUTURE);

        //when
        final boolean test = predicate.test(lightContract);

        //then
        assertThat(test).isFalse();
    }

    private LightContract createLightContract(int carrierId, LocalDate effectiveFrom, LocalDate effectiveUntil) {
        return LightContract.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .carrierParticipantId(carrierId)
                .contractNumber("SUP")
                .effectiveFrom(effectiveFrom)
                .effectiveUntil(effectiveUntil)
                .totalBooked(500)
                .totalMqc(500)
                .build();
    }
}
