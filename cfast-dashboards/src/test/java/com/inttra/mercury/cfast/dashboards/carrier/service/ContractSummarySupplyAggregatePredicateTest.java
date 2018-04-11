package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.inttra.mercury.cfast.dashboards.carrier.predicate.ContractSummarySupplyAggregatePredicate;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ContractSummarySupplyAggregatePredicateTest {
    private static final int GLOBAL_PARTICIPANT_ID = 456;
    private static final int CARRIER_ID = 123;

    @Test
    public void shouldTestPositiveOnMatchingGlobalParticipantId() {
        //given
        final SupplyAggregate supplyAggregate = createSupplyAggregate(CARRIER_ID, GLOBAL_PARTICIPANT_ID, null);
        final ContractSummarySupplyAggregatePredicate predicate =
                new ContractSummarySupplyAggregatePredicate(GLOBAL_PARTICIPANT_ID, null, CARRIER_ID);

        //when
        final boolean test = predicate.test(supplyAggregate);

        //then
        assertThat(test).isTrue();
    }

    @Test
    public void shouldTestNegativeOnNoMatchingGlobalParticipantId() {
        //given
        final SupplyAggregate supplyAggregate = createSupplyAggregate(CARRIER_ID, GLOBAL_PARTICIPANT_ID + 1, null);
        final ContractSummarySupplyAggregatePredicate predicate =
                new ContractSummarySupplyAggregatePredicate(GLOBAL_PARTICIPANT_ID, null, CARRIER_ID);

        //when
        final boolean test = predicate.test(supplyAggregate);

        //then
        assertThat(test).isFalse();
    }

    @Test
    public void shouldTestPositiveOnMatchingCarrierParticipantId() {
        //given
        final SupplyAggregate supplyAggregate = createSupplyAggregate(CARRIER_ID, GLOBAL_PARTICIPANT_ID, null);
        final ContractSummarySupplyAggregatePredicate predicate =
                new ContractSummarySupplyAggregatePredicate(GLOBAL_PARTICIPANT_ID, null, CARRIER_ID);

        //when
        final boolean test = predicate.test(supplyAggregate);

        //then
        assertThat(test).isTrue();
    }

    @Test
    public void shouldTestNegativeOnNoMatchingCarrierParticipantId() {
        //given
        final SupplyAggregate supplyAggregate = createSupplyAggregate(CARRIER_ID + 1, GLOBAL_PARTICIPANT_ID, null);
        final ContractSummarySupplyAggregatePredicate predicate =
                new ContractSummarySupplyAggregatePredicate(GLOBAL_PARTICIPANT_ID, null, CARRIER_ID);

        //when
        final boolean test = predicate.test(supplyAggregate);

        //then
        assertThat(test).isFalse();
    }

    @Test
    public void shouldTestPositiveOnMatchingTradelane() {
        //given
        final String tradeLane = "BOOT";
        final SupplyAggregate supplyAggregate = createSupplyAggregate(CARRIER_ID, GLOBAL_PARTICIPANT_ID, tradeLane);
        final ContractSummarySupplyAggregatePredicate predicate =
                new ContractSummarySupplyAggregatePredicate(GLOBAL_PARTICIPANT_ID, tradeLane, CARRIER_ID);

        //when
        final boolean test = predicate.test(supplyAggregate);

        //then
        assertThat(test).isTrue();
    }

    @Test
    public void shouldTestNegativeOnNoMatchingTradelane() {
        //given
        final SupplyAggregate supplyAggregate = createSupplyAggregate(CARRIER_ID , GLOBAL_PARTICIPANT_ID, "VIS");
        final ContractSummarySupplyAggregatePredicate predicate =
                new ContractSummarySupplyAggregatePredicate(GLOBAL_PARTICIPANT_ID, "BOOT", CARRIER_ID);

        //when
        final boolean test = predicate.test(supplyAggregate);

        //then
        assertThat(test).isFalse();
    }

    private SupplyAggregate createSupplyAggregate(int carrierId, int globalParticipantId, String tradeLane) {
        final SupplyAggrKey supplyAggrKey = SupplyAggrKey.builder()
                .carrierId(carrierId)
                .contractId("RIVIER")
                .globalParticipantId(globalParticipantId)
                .tradeLane(tradeLane)
                .build();
        return SupplyAggregate.builder()
                .key(supplyAggrKey)
                .totalAllocated(500)
                .totalBooked(500)
                .totalQty(500)
                .build();
    }
}
