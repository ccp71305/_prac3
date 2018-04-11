package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.inttra.mercury.cfast.dashboards.carrier.model.ContractSummary;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.ContractSummaryContractPredicate;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.ContractSummarySupplyAggregatePredicate;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.util.NumberUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class CarrierDashboardServiceTest {
    private static final int GLOBAL_PARTICIPANT_ID = 123;
    private static final int CARRIER_ID = 456;
    private static final LocalDate NOW = LocalDate.of(2018, 4, 4);
    private static final LocalDate BEFORE = NOW.minusYears(1);
    private static final LocalDate AFTER = NOW.plusYears(1);

    @Mock
    private Store<String, LightContract> contractStore;

    @Mock
    private Store<SupplyAggrKey, SupplyAggregate> supplyAggregateStore;

    private CarrierDashboardService carrierDashboardService;

    @Before
    public void beforeEach() {
        carrierDashboardService = new CarrierDashboardService(contractStore, supplyAggregateStore);
    }

    @Test
    public void shouldCreateOneContractSummary() {
        //given
        final String contractId = "RIVIER";
        final LightContract lightContract = createLightContract(contractId, 100, 120);
        final SupplyAggregate supplyAggregate1 = createSupplyAggregate(contractId, 30, 30, 40);
        final SupplyAggregate supplyAggregate2 = createSupplyAggregate(contractId, 70, 70, 80);
        given(contractStore.query(eq(new ContractSummaryContractPredicate(GLOBAL_PARTICIPANT_ID, CARRIER_ID, NOW, ContractStatus.ACTIVE))))
                .willReturn(Collections.singletonList(lightContract));
        given(supplyAggregateStore.query(eq(new ContractSummarySupplyAggregatePredicate(GLOBAL_PARTICIPANT_ID, null, CARRIER_ID))))
                .willReturn(Arrays.asList(supplyAggregate1, supplyAggregate2));

        //when
        final List<ContractSummary> contractSummaries = carrierDashboardService.getContractSummaries(
                GLOBAL_PARTICIPANT_ID, CARRIER_ID, NOW, ContractStatus.ACTIVE, null);

        //then
        assertThat(contractSummaries).containsExactly(
                createContractSummary(contractId, 120, 100, 120, 100)
        );
    }

    @Test
    public void shouldCreateTwoContractSummaries() {
        //given
        final String contractId1 = "RIVIER";
        final LightContract lightContract1 = createLightContract(contractId1, 100, 120);
        final SupplyAggregate supplyAggregate1 = createSupplyAggregate(contractId1, 30, 30, 40);
        final SupplyAggregate supplyAggregate2 = createSupplyAggregate(contractId1, 70, 70, 80);
        final String contractId2 = "BOOT";
        final LightContract lightContract2 = createLightContract(contractId2, 150, 300);
        final SupplyAggregate supplyAggregate3 = createSupplyAggregate(contractId2, 60, 50, 120);
        final SupplyAggregate supplyAggregate4 = createSupplyAggregate(contractId2, 30, 30, 50);
        final SupplyAggregate supplyAggregate5 = createSupplyAggregate(contractId2, 70, 70, 80);
        given(contractStore.query(eq(new ContractSummaryContractPredicate(GLOBAL_PARTICIPANT_ID, CARRIER_ID, NOW, ContractStatus.ACTIVE))))
                .willReturn(Arrays.asList(lightContract1, lightContract2));
        given(supplyAggregateStore.query(eq(new ContractSummarySupplyAggregatePredicate(GLOBAL_PARTICIPANT_ID, null, CARRIER_ID))))
                .willReturn(Arrays.asList(supplyAggregate1, supplyAggregate2, supplyAggregate3, supplyAggregate4, supplyAggregate5));

        //when
        final List<ContractSummary> contractSummaries = carrierDashboardService.getContractSummaries(
                GLOBAL_PARTICIPANT_ID, CARRIER_ID, NOW, ContractStatus.ACTIVE, null);

        //then
        assertThat(contractSummaries).containsExactly(
                createContractSummary(contractId1, 120, 100, 120, 100),
                createContractSummary(contractId2, 300, 150, 250, 160)
        );
    }

    private ContractSummary createContractSummary(String contractId, int totalMqc, int totalBooked,
                                                  int totalSupplied, int totalAllocated) {
        return ContractSummary.builder()
                .carrierId(CARRIER_ID)
                .contractId(contractId)
                .contractNumber(contractId + "Number")
                .totalMqc(totalMqc)
                .bookedQty(totalBooked)
                .suppliedQty(totalSupplied)
                .allocatedQty(totalAllocated)
                .bookedPercentage(NumberUtils.divideToPercentage(totalBooked, totalMqc, 0))
                .suppliedPercentage(NumberUtils.divideToPercentage(totalSupplied, totalMqc, 0))
                .allocatedPercentage(NumberUtils.divideToPercentage(totalAllocated, totalMqc, 0))
                .effectiveFrom(BEFORE)
                .effectiveUntil(AFTER)
                .build();
    }

    private LightContract createLightContract(String contractId, double totalBooked, int totalMqc) {
        return LightContract.builder()
                .carrierParticipantId(CARRIER_ID)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .contractNumber(contractId + "Number")
                .uniqueId(contractId)
                .effectiveFrom(BEFORE)
                .effectiveUntil(AFTER)
                .totalBooked(totalBooked)
                .totalMqc(totalMqc)
                .build();
    }

    private SupplyAggregate createSupplyAggregate(String contractId, int totalAllocated,
                                                  int totalBooked, int totalSupplied) {
        final SupplyAggrKey supplyAggrKey = SupplyAggrKey.builder()
                .carrierId(CARRIER_ID)
                .contractId(contractId)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .tradeLane("VISTULA")
                .build();
        return SupplyAggregate.builder()
                .key(supplyAggrKey)
                .totalAllocated(totalAllocated)
                .totalBooked(totalBooked)
                .totalQty(totalSupplied)
                .build();
    }
}
